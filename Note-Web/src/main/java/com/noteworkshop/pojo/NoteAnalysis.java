package com.noteworkshop.pojo;

import java.util.List;

public record NoteAnalysis(
        String summary,
        List<String> tags,
        String category
) {}