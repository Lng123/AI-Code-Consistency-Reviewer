package com.reviewer.model;

public record ReviewFinding(Category category, Severity severity, String title,
                            String description, String recommendation) {
    public enum Category { NAMING, DUPLICATION, IMPLEMENTATION }
    public enum Severity { LOW, MEDIUM, HIGH }
}
