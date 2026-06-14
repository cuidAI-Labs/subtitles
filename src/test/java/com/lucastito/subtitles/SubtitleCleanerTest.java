package com.lucastito.subtitles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SubtitleCleanerTest {
    private final SubtitleCleaner cleaner = new SubtitleCleaner();

    @Test
    void removesCueNumbersTimestampsAndBlankLines() {
        List<String> result = cleaner.extractText(List.of(
                "\uFEFF1",
                "00:00:01,000 --> 00:00:03,000",
                "Primeira fala.",
                "",
                "2",
                "00:00:04,000 --> 00:00:06,000",
                "Segunda fala."));

        assertEquals(List.of("Primeira fala.", "Segunda fala."), result);
    }

    @Test
    void preservesNumericDialogueWhenItIsNotACueNumber() {
        List<String> result = cleaner.extractText(List.of(
                "1",
                "00:00:01,000 --> 00:00:03,000",
                "911",
                "é o número de emergência."));

        assertEquals(List.of("911", "é o número de emergência."), result);
    }

    @Test
    void acceptsMalformedButRecognizableTimestamps() {
        List<String> result = cleaner.extractText(List.of(
                "9999",
                "00:00:0,500 --> 00:00:2,00",
                "Texto final."));

        assertEquals(List.of("Texto final."), result);
    }

    @Test
    void writesUtf8OutputAndCreatesParentDirectory(@TempDir Path temporaryDirectory)
            throws IOException {
        Path input = temporaryDirectory.resolve("exemplo.srt");
        Path output = temporaryDirectory.resolve("resultado").resolve("exemplo.txt");
        Files.writeString(
                input,
                "1\n00:00:01,000 --> 00:00:03,000\nAcentuação: olá, você.\n",
                StandardCharsets.UTF_8);

        CleaningResult result = cleaner.clean(input, output);

        assertEquals(1, result.textLineCount());
        assertEquals(
                "Acentuação: olá, você." + System.lineSeparator(),
                Files.readString(output, StandardCharsets.UTF_8));
    }

    @Test
    void refusesToOverwriteInput(@TempDir Path temporaryDirectory) throws IOException {
        Path input = temporaryDirectory.resolve("exemplo.srt");
        Files.writeString(input, "texto", StandardCharsets.UTF_8);

        assertThrows(IllegalArgumentException.class, () -> cleaner.clean(input, input));
    }
}
