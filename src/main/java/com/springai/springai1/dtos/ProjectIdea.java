package com.springai.springai1.dtos;

import java.util.List;

public record ProjectIdea (
    String title,
    String description,
    String difficulty,
    List<String> skillsLearned
) {}
