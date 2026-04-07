package com.hastakshara.model;

public class Gesture<T> {

    private final int id;
    private final T letter;
    private final String category;
    private final String imagePath;
    private final String description;
    private final String hint;
    private final int difficultyLevel;
    private final int points;

    public Gesture(int id, T letter, String category, String imagePath, String description,
                   String hint, int difficultyLevel, int points) {
        this.id = id;
        this.letter = letter;
        this.category = category;
        this.imagePath = imagePath;
        this.description = description;
        this.hint = hint;
        this.difficultyLevel = difficultyLevel;
        this.points = points;
    }

    public int getId() {
        return id;
    }

    public T getLetter() {
        return letter;
    }

    public String getCategory() {
        return category;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getDescription() {
        return description;
    }

    public String getHint() {
        return hint;
    }

    public int getDifficultyLevel() {
        return difficultyLevel;
    }

    public int getPoints() {
        return points;
    }
}
