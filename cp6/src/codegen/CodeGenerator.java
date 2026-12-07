package codegen;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import ast.*;
import symbols.Categoria;
import symbols.Symbol;
import visitor.Visitor;

/**
 * Gera codigo C a partir da AST ja identificada e tipada.
 * Nomes C sao associados a nos da AST, evitando colisao entre sombras.
 */
public class CodeGenerator implements Visitor<String> {

    private final Map<Node, String> nomes = new IdentityHashMap<>();
    private final StringBuilder saida = new StringBuilder();
    private int contador = 0;
    private boolean temPrincipal = false;
    private Tipo retornoAtual = Tipo.VOID;

    public static String generate(Program program) {
        CodeGenerator g = new CodeGenerator();
        g.preparar(program);
        g.visitProgram(program);
        return g.saida.toString();
    }

    private void preparar(Program program) {
        if (program == null || program.decls == null) {
            return;
        }
        for (TopDecl decl : program.decls) {
            if (decl instanceof FuncDecl) {
                FuncDecl f = (FuncDecl) decl;
                nomes.put(f, novoNome("f"));
                for (Param p : f.params) {
                    nomes.put(p, novoNome("p"));
                }
                prepararBloco(f.body);
                if (f.name.equals("principal")) {
                    temPrincipal = true;
                }
            } else if (decl instanceof ProcDecl) {
                ProcDecl p = (ProcDecl) decl;
                nomes.put(p, novoNome("p"));
                for (Param param : p.params) {
                    nomes.put(param, novoNome("p"));
                }
                prepararBloco(p.body);
                if (p.name.equals("principal")) {
                    temPrincipal = true;
                }
            } else if (decl instanceof VarDecl) {
                VarDecl v = (VarDecl) decl;
                nomes.put(v, novoNome("g"));
            }
        }
    }

    private void prepararBloco(Block b) {
        if (b == null || b.stmts == null) {
            return;
        }
        for (Stmt s : b.stmts) {
            if (s instanceof VarDecl) {
                nomes.put((VarDecl) s, novoNome("l"));
            } else if (s instanceof Block) {
                prepararBloco((Block) s);
            } else if (s instanceof If) {
                If i = (If) s;
                prepararBloco(i.thenBlock);
                if (i.elseBranch != null) {
                    prepararStmt(i.elseBranch);
                }
            } else if (s instanceof While) {
                prepararBloco(((While) s).body);
            }
        }
    }

    private void prepararStmt(Stmt s) {
        if (s instanceof Block) {
            prepararBloco((Block) s);
        } else if (s instanceof If) {
            If i = (If) s;
            prepararBloco(i.thenBlock);
            if (i.elseBranch != null) {
                prepararStmt(i.elseBranch);
            }
        } else if (s instanceof While) {
            prepararBloco(((While) s).body);
        } else if (s instanceof VarDecl) {
            nomes.put((VarDecl) s, novoNome("l"));
        }
    }

    private String novoNome(String prefixo) {
        return "__" + prefixo + "_" + (++contador);
    }

    private String nomeDoDecl(Symbol s) {
        if (s == null || s.node == null) {
            return null;
        }
        return nomes.get(s.node);
    }

    private static String tipoC(Tipo t) {
        if (t == Tipo.DOUBLE) return "double";
        if (t == Tipo.BOOL) return "int";
        if (t == Tipo.CHAR) return "char";
        if (t == Tipo.STRING) return "const char *";
        if (t == Tipo.VOID) return "void";
        return "int";
    }

    private void cabecalho() {
        saida.append("#include <stdio.h>\n");
        saida.append("#include <stdbool.h>\n");
        saida.append("#include <stdarg.h>\n\n");
        saida.append("static void __escreve(int quantidade, const char *formatos, ...) {\n");
        saida.append("    va_list args;\n");
        saida.append("    va_start(args, formatos);\n");
        saida.append("    for (int i = 0; i < quantidade; i++) {\n");
        saida.append("        if (i > 0) putchar(' ');\n");
        saida.append("        switch (formatos[i]) {\n");
        saida.append("            case 'i': printf(\"%d\", va_arg(args, int)); break;\n");
        saida.append("            case 'd': printf(\"%g\", va_arg(args, double)); break;\n");
        saida.append("            case 'b': printf(\"%s\", va_arg(args, int) ? \"true\" : \"false\"); break;\n");
        saida.append("            case 'c': printf(\"%c\", va_arg(args, int)); break;\n");
        saida.append("            case 's': printf(\"%s\", va_arg(args, const char *)); break;\n");
        saida.append("        }\n");
        saida.append("    }\n");
        saida.append("    va_end(args);\n");
        saida.append("    putchar('\\n');\n");
        saida.append("}\n\n");
    }

    @Override
    public String visitProgram(Program n) {
        cabecalho();

        if (n.decls != null) {
            for (TopDecl d : n.decls) {
                if (d instanceof FuncDecl) {
                    FuncDecl f = (FuncDecl) d;
                    saida.append(tipoC(f.returnType.tipo)).append(" ")
                            .append(nomes.get(f)).append("(");
                    parametros(f.params);
                    saida.append(");\n");
                } else if (d instanceof ProcDecl) {
                    ProcDecl p = (ProcDecl) d;
                    saida.append("void ").append(nomes.get(p)).append("(");
                    parametros(p.params);
                    saida.append(");\n");
                }
            }
        }
        saida.append("\n");

        if (n.decls != null) {
            for (TopDecl d : n.decls) {
                if (d instanceof VarDecl) {
                    d.accept(this);
                }
            }
            for (TopDecl d : n.decls) {
                if (d instanceof FuncDecl || d instanceof ProcDecl) {
                    d.accept(this);
                }
            }
        }

        if (temPrincipal) {
            saida.append("\nint main(void) {\n");
            saida.append("    ");
            for (TopDecl d : n.decls) {
                if (d instanceof ProcDecl && ((ProcDecl) d).name.equals("principal")) {
                    saida.append(nomes.get(d)).append("();\n");
                    break;
                }
            }
            saida.append("    return 0;\n");
            saida.append("}\n");
        } else {
            saida.append("\nint main(void) {\n");
            saida.append("    fprintf(stderr, \"erro: procedimento principal nao encontrado\\\\n\");\n");
            saida.append("    return 1;\n");
            saida.append("}\n");
        }
        return "";
    }

    private void parametros(List<Param> params) {
        if (params == null || params.isEmpty()) {
            return;
        }
        for (int i = 0; i < params.size(); i++) {
            if (i > 0) saida.append(", ");
            Param p = params.get(i);
            saida.append(tipoC(p.type.tipo)).append(" ").append(nomes.get(p));
        }
    }

    @Override
    public String visitVarDecl(VarDecl n) {
        String nome = nomes.get(n);
        if (n.init == null) {
            String valor = n.type.tipo == Tipo.STRING ? "NULL" : "0";
            saida.append(tipoC(n.type.tipo)).append(" ").append(nome).append(" = ").append(valor).append(";\n");
            return "";
        }
        String expr = expr(n.init);
        if (n.type.tipo == Tipo.DOUBLE && n.init.tipo == Tipo.INT) {
            expr = "(double)(" + expr + ")";
        }
        saida.append(tipoC(n.type.tipo)).append(" ").append(nome).append(" = ").append(expr).append(";\n");
        return "";
    }

    @Override
    public String visitFuncDecl(FuncDecl n) {
        retornoAtual = n.returnType.tipo;
        saida.append(tipoC(n.returnType.tipo)).append(" ").append(nomes.get(n)).append("(");
        parametros(n.params);
        saida.append(") ");
        n.body.accept(this);
        saida.append("\n");
        retornoAtual = Tipo.VOID;
        return "";
    }

    @Override
    public String visitProcDecl(ProcDecl n) {
        retornoAtual = Tipo.VOID;
        saida.append("void ").append(nomes.get(n)).append("(");
        parametros(n.params);
        saida.append(") ");
        n.body.accept(this);
        saida.append("\n");
        return "";
    }

    @Override public String visitParam(Param n) { return nomes.get(n); }
    @Override public String visitType(TypeNode n) { return tipoC(n.tipo); }

    @Override
    public String visitBlock(Block n) {
        saida.append("{\n");
        if (n.stmts != null) {
            for (Stmt s : n.stmts) {
                s.accept(this);
            }
        }
        saida.append("}\n");
        return "";
    }

    @Override
    public String visitAssign(Assign n) {
        String alvo = n.decl == null ? "__indefinido_" + n.name : nomeDoDecl(n.decl);
        String valor = expr(n.value);
        if (n.decl != null && n.decl.type == Tipo.DOUBLE && n.value.tipo == Tipo.INT) {
            valor = "(double)(" + valor + ")";
        }
        saida.append("    ").append(alvo).append(" = ").append(valor).append(";\n");
        return "";
    }

    @Override
    public String visitCallStmt(CallStmt n) {
        String call = exprCall(n.call, true);
        saida.append("    ").append(call).append(";\n");
        return "";
    }

    @Override
    public String visitIf(If n) {
        saida.append("    if (").append(expr(n.cond)).append(") ");
        n.thenBlock.accept(this);
        if (n.elseBranch != null) {
            saida.append("    else ");
            if (n.elseBranch instanceof Block) {
                n.elseBranch.accept(this);
            } else if (n.elseBranch instanceof If) {
                saida.append("if (").append(expr(((If) n.elseBranch).cond)).append(") ");
                ((If) n.elseBranch).thenBlock.accept(this);
                emitElseIf((If) n.elseBranch);
            } else {
                n.elseBranch.accept(this);
            }
        }
        return "";
    }

    private void emitElseIf(If n) {
        if (n.elseBranch == null) return;
        saida.append("    else ");
        if (n.elseBranch instanceof Block) {
            n.elseBranch.accept(this);
        } else if (n.elseBranch instanceof If) {
            If outro = (If) n.elseBranch;
            saida.append("if (").append(expr(outro.cond)).append(") ");
            outro.thenBlock.accept(this);
            emitElseIf(outro);
        } else {
            n.elseBranch.accept(this);
        }
    }

    @Override
    public String visitWhile(While n) {
        saida.append("    while (").append(expr(n.cond)).append(") ");
        n.body.accept(this);
        return "";
    }

    @Override
    public String visitReturn(Return n) {
        saida.append("    ");
        if (n.value == null) {
            saida.append("return;\n");
        } else {
            String valor = expr(n.value);
            if (retornoAtual == Tipo.DOUBLE && n.value.tipo == Tipo.INT) {
                valor = "(double)(" + valor + ")";
            }
            saida.append("return ").append(valor).append(";\n");
        }
        return "";
    }

    @Override public String visitIntLit(IntLit n) { return n.lexeme; }
    @Override public String visitDoubleLit(DoubleLit n) { return n.lexeme; }
    @Override public String visitBoolLit(BoolLit n) { return n.value ? "1" : "0"; }
    @Override public String visitCharLit(CharLit n) { return "'" + escapeCChar(n.valor) + "'"; }
    @Override public String visitStringLit(StringLit n) { return "\"" + escapeCString(n.valor) + "\""; }

    @Override
    public String visitId(Id n) {
        if (n.decl == null) return "0";
        String nome = nomeDoDecl(n.decl);
        return nome == null ? "0" : nome;
    }

    @Override
    public String visitBin(Bin n) {
        String esq = expr(n.left);
        String dir = expr(n.right);
        if (n.tipo == Tipo.DOUBLE) {
            if (n.left.tipo == Tipo.INT) esq = "(double)(" + esq + ")";
            if (n.right.tipo == Tipo.INT) dir = "(double)(" + dir + ")";
        }
        String op = n.op.simbolo();
        if (op.equals("&&")) op = "&&";
        if (op.equals("||")) op = "||";
        if (op.equals("==")) op = "==";
        if (op.equals("!=")) op = "!=";
        return "(" + esq + " " + op + " " + dir + ")";
    }

    @Override
    public String visitUnary(Unary n) {
        String op = n.op == UnOp.NOT ? "!" : "-";
        return "(" + op + expr(n.operand) + ")";
    }

    @Override
    public String visitCall(Call n) {
        return exprCall(n, false);
    }

    private String exprCall(Call n, boolean comoComando) {
        if (n.decl != null && n.name.equals("escreve")) {
            StringBuilder formatos = new StringBuilder();
            StringBuilder args = new StringBuilder();
            if (n.args != null) {
                for (int i = 0; i < n.args.size(); i++) {
                    Expr arg = n.args.get(i);
                    String valor = expr(arg);
                    char formato = formato(arg.tipo);
                    if (arg.tipo == Tipo.DOUBLE) valor = "(double)(" + valor + ")";
                    formatos.append(formato);
                    if (args.length() > 0) args.append(", ");
                    args.append(valor);
                }
            }
            String chamada = "__escreve(" + n.args.size() + ", \"" + formatos + "\"";
            if (args.length() > 0) chamada += ", " + args;
            return chamada + ")";
        }
        String nome = n.decl == null ? "__indefinida_" + n.name : nomeDoDecl(n.decl);
        if (nome == null) nome = "__indefinida_" + n.name;
        StringBuilder b = new StringBuilder(nome).append("(");
        if (n.args != null) {
            for (int i = 0; i < n.args.size(); i++) {
                if (i > 0) b.append(", ");
                Expr arg = n.args.get(i);
                String valor = expr(arg);
                if (n.decl != null && n.decl.paramTypes != null
                        && i < n.decl.paramTypes.size()
                        && n.decl.paramTypes.get(i) == Tipo.DOUBLE
                        && arg.tipo == Tipo.INT) {
                    valor = "(double)(" + valor + ")";
                }
                b.append(valor);
            }
        }
        b.append(")");
        return b.toString();
    }

    private char formato(Tipo t) {
        if (t == Tipo.DOUBLE) return 'd';
        if (t == Tipo.BOOL) return 'b';
        if (t == Tipo.CHAR) return 'c';
        if (t == Tipo.STRING) return 's';
        return 'i';
    }

    private String expr(Expr e) {
        if (e == null) return "0";
        String r = e.accept(this);
        e.tipo = e.tipo == null ? Tipo.ERRO : e.tipo;
        return r;
    }

    private static String escapeCString(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    private static String escapeCChar(String s) {
        if (s == null) return "";
        return escapeCString(s).replace("'", "\\'");
    }
}
