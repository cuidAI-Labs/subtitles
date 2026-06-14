package com.lucastito.subtitles;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class Application {
    private static final String HELP = """
            Uso:
              java -jar subtitle-cleaner.jar <entrada.srt> [saida.txt]
              java -jar subtitle-cleaner.jar <pasta> [pasta-de-saida]

            Quando a entrada é uma pasta, todos os arquivos .srt diretamente
            dentro dela são convertidos para arquivos .txt.
            """;

    private Application() {
    }

    public static void main(String[] args) {
        int exitCode = run(args, System.out, System.err);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length == 1 && ("--help".equals(args[0]) || "-h".equals(args[0]))) {
            out.print(HELP);
            return 0;
        }

        if (args.length < 1 || args.length > 2) {
            err.print(HELP);
            return 2;
        }

        Path input = Path.of(args[0]).toAbsolutePath().normalize();
        if (!Files.exists(input)) {
            err.println("Entrada não encontrada: " + input);
            return 2;
        }

        SubtitleCleaner cleaner = new SubtitleCleaner();

        try {
            if (Files.isDirectory(input)) {
                Path outputDirectory = args.length == 2
                        ? Path.of(args[1]).toAbsolutePath().normalize()
                        : input.resolve("texto-limpo");

                List<CleaningResult> results = cleaner.cleanDirectory(input, outputDirectory);
                if (results.isEmpty()) {
                    out.println("Nenhum arquivo .srt encontrado em: " + input);
                    return 0;
                }

                results.forEach(result -> printResult(result, out));
                return 0;
            }

            Path output = args.length == 2
                    ? Path.of(args[1]).toAbsolutePath().normalize()
                    : SubtitleCleaner.defaultOutputFor(input);

            printResult(cleaner.clean(input, output), out);
            return 0;
        } catch (IllegalArgumentException | IOException exception) {
            err.println("Erro: " + exception.getMessage());
            return 1;
        }
    }

    private static void printResult(CleaningResult result, PrintStream out) {
        out.printf(
                "Convertido: %s -> %s (%d linhas de texto)%n",
                result.input().getFileName(),
                result.output(),
                result.textLineCount());
    }
}
