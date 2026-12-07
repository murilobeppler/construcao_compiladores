import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import ast.Program;
import codegen.CodeGenerator;
import tipos.Verificador;

public class CodeGeneratorTest {

    private static Program parse(String fonte) {
        ParseResult r = new Parser(new Scanner(fonte)).parse();
        if (!r.aceito) {
            throw new IllegalStateException("programa nao deve ter erros lexicos/sintaticos");
        }
        return r.program;
    }

    private static void check(String nome, boolean cond) {
        if (!cond) {
            throw new AssertionError(nome);
        }
        System.out.println("[OK] " + nome);
    }

    private static void testaArquivo(String caminho) throws Exception {
        String fonte = Files.readString(Path.of(caminho), StandardCharsets.UTF_8);
        Program p = parse(fonte);
        Verificador v = Verificador.verifica(p);
        check(caminho + " sem erros semanticos", v.ok());
        String c = CodeGenerator.generate(p);
        check(caminho + " gera codigo C", c.contains("int main(void)") && c.contains("__escreve"));
    }

    public static void main(String[] args) throws Exception {
        testaArquivo("test/programas/apresentacao-variaveis.txt");
        testaArquivo("test/programas/apresentacao-funcao.txt");
        System.out.println("=== CodeGeneratorTest: todos os testes passaram ===");
    }
}
