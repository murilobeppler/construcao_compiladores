import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import codegen.CodeGenerator;
import tipos.Verificador;

public class CompiladorMain {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Uso: java -cp out CompiladorMain <arquivo-fonte> [arquivo-saida.c] [--executar]");
            return;
        }

        String fonte = Files.readString(Path.of(args[0]), StandardCharsets.UTF_8);
        ParseResult r = new Parser(new Scanner(fonte)).parse();

        if (!r.aceito) {
            List<Object[]> todos = new ArrayList<>();
            for (LexicalError e : r.lexicalErrors) {
                todos.add(new Object[]{e.line, e.col, e.toString()});
            }
            for (SyntaxError e : r.syntaxErrors) {
                todos.add(new Object[]{e.line, e.col, e.toString()});
            }
            todos.sort((a, b) -> {
                int c = Integer.compare((Integer) a[0], (Integer) b[0]);
                return c != 0 ? c : Integer.compare((Integer) a[1], (Integer) b[1]);
            });
            for (Object[] e : todos) {
                System.out.println(e[2]);
            }
            System.out.println("REJEITADO (" + todos.size() + " erro(s) léxicos/sintáticos)");
            System.exit(1);
        }

        Verificador v = Verificador.verifica(r.program);
        if (!v.ok()) {
            System.out.println(v.formata());
            System.out.println("REJEITADO (" + v.erros.size() + " erro(s) semânticos)");
            System.exit(1);
        }

        String c = CodeGenerator.generate(r.program);
        Path saida = args.length > 1 && !args[1].equals("--executar")
                ? Path.of(args[1])
                : Path.of("programa.c");
        Files.writeString(saida, c, StandardCharsets.UTF_8);
        System.out.println(v.formata());
        System.out.println("ACEITO (codigo C gerado em " + saida + ")");

        boolean executar = false;
        for (String arg : args) {
            if (arg.equals("--executar")) executar = true;
        }
        if (executar) {
            Path executavel = saida.toAbsolutePath().resolveSibling(
                    saida.getFileName().toString().replaceAll("\\.c$", ""));
            ProcessBuilder cc = new ProcessBuilder("gcc", "-std=c11", "-Wall",
                    "-Wextra", "-o", executavel.toString(), saida.toString());
            cc.inheritIO();
            Process comp = cc.start();
            if (comp.waitFor() != 0) {
                System.out.println("FALHA ao compilar o codigo C");
                System.exit(1);
            }
            ProcessBuilder rodar = new ProcessBuilder(executavel.toString());
            rodar.inheritIO();
            Process exec = rodar.start();
            int codigo = exec.waitFor();
            System.out.println("PROGRAMA executado (codigo de saida " + codigo + ")");
        }
    }
}
