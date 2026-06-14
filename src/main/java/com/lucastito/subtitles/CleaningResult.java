package com.lucastito.subtitles;

import java.nio.file.Path;

public record CleaningResult(
        Path input,
        Path output,
        int sourceLineCount,
        int textLineCount) {
}
