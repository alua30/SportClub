package com.sportclub.model;

public enum TrainingType {
    CARDIO("Кардио"),
    STRENGTH("Күш"),
    YOGA("Йога");

    private final String title;

    TrainingType(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
