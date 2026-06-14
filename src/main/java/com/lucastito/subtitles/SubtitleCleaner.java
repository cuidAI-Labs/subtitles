package com.lucastito.subtitles;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class SubtitleCleaner {
    private static final Pattern CUE_NUMBER = Pattern.compile("\\d+");
    private static final Pattern TIMESTAMP = Pattern.compile(
            "\\d+:\\d+:\\d+[,.]\\d+\\s+-->\\s+"
                    + "\\d+:\\d+:\\d+[,.]\\d+(?:\\s+.*)?");

    public CleaningResult clean(Path input, Path output) throws IOException {
        Path normalizedInput = input.toAbsolutePath().normalize();
        Path normalizedOutput = output.toAbsolutePath().normalize();

        validateInput(normalizedInput);
        if (normalizedInput.equals(normalizedOutput)) {
            throw new IllegalArgumentException("A saída não pode sobrescrever o arquivo de entrada.");
        }

        List<String> sourceLines = Files.readAllLines(normalizedInput, StandardCharsets.UTF_8);
        List<String> textLines = extractText(sourceLines);

        Path parent = normalizedOutput.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                normalizedOutput,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (String line : textLines) {
                writer.write(line);
                writer.newLine();
            }
        }

        return new CleaningResult(
                normalizedInput,
                normalizedOutput,
                sourceLines.size(),
                textLines.size());
    }

    public List<CleaningResult> cleanDirectory(Path inputDirectory, Path outputDirectory)
            throws IOException {
        Path normalizedInput = inputDirectory.toAbsolutePath().normalize();
        Path normalizedOutput = outputDirectory.toAbsolutePath().normalize();

        if (!Files.isDirectory(normalizedInput)) {
            throw new IllegalArgumentException("A entrada não é uma pasta: " + normalizedInput);
        }
        if (Files.exists(normalizedOutput) && !Files.isDirectory(normalizedOutput)) {
            throw new IllegalArgumentException("A saída precisa ser uma pasta: " + normalizedOutput);
        }

        List<Path> subtitleFiles;
        try (Stream<Path> paths = Files.list(normalizedInput)) {
            subtitleFiles = paths
                    .filter(Files::isRegularFile)
                    .filter(SubtitleCleaner::isSrt)
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList();
        }

        List<CleaningResult> results = new ArrayList<>();
        for (Path subtitleFile : subtitleFiles) {
            results.add(clean(
                    subtitleFile,
                    normalizedOutput.resolve(outputFileName(subtitleFile))));
        }
        return List.copyOf(results);
    }

    public List<String> extractText(List<String> sourceLines) {
        List<String> textLines = new ArrayList<>();

        for (int index = 0; index < sourceLines.size(); index++) {
            String line = removeBom(sourceLines.get(index));
            String trimmedLine = line.strip();

            if (trimmedLine.isEmpty() || isTimestamp(trimmedLine)) {
                continue;
            }

            if (CUE_NUMBER.matcher(trimmedLine).matches()
                    && nextNonBlankLineIsTimestamp(sourceLines, index + 1)) {
                continue;
            }

            textLines.add(trimmedLine);
        }

        return List.copyOf(textLines);
    }

    public static Path defaultOutputFor(Path input) {
        Path normalizedInput = input.toAbsolutePath().normalize();
        return normalizedInput.resolveSibling(outputFileName(normalizedInput));
    }

    private static void validateInput(Path input) {
        if (!Files.isRegularFile(input)) {
            throw new IllegalArgumentException("A entrada não é um arquivo: " + input);
        }
        if (!isSrt(input)) {
            throw new IllegalArgumentException("A entrada precisa ter a extensão .srt: " + input);
        }
    }

    private static boolean nextNonBlankLineIsTimestamp(List<String> lines, int startIndex) {
        for (int index = startIndex; index < lines.size(); index++) {
            String candidate = removeBom(lines.get(index)).strip();
            if (!candidate.isEmpty()) {
                return isTimestamp(candidate);
            }
        }
        return false;
    }

    private static boolean isTimestamp(String line) {
        return TIMESTAMP.matcher(line).matches();
    }

    private static boolean isSrt(Path path) {
        return path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".srt");
    }

    private static String outputFileName(Path input) {
        String fileName = input.getFileName().toString();
        int extensionStart = fileName.lastIndexOf('.');
        String baseName = extensionStart > 0 ? fileName.substring(0, extensionStart) : fileName;
        return baseName + ".txt";
    }

    private static String removeBom(String line) {
        return line.startsWith("\uFEFF") ? line.substring(1) : line;
    }
}
