package com.hastakshara.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameSession {

    private final int playerId;
    private final String difficulty;
    private final int totalQuestions;
    private final List<String> answeredLetters;
    private int score;
    private int correctCount;
    private int wrongCount;
    private LocalDateTime completedAt;

    public GameSession(int playerId, String difficulty, int totalQuestions) {
        this.playerId = playerId;
        this.difficulty = difficulty;
        this.totalQuestions = totalQuestions;
        this.answeredLetters = new ArrayList<>();
        this.completedAt = LocalDateTime.now();
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getScore() {
        return score;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getWrongCount() {
        return wrongCount;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public List<String> getAnsweredLetters() {
        return Collections.unmodifiableList(answeredLetters);
    }

    public void markCorrect(String letter, int points) {
        answeredLetters.add(letter);
        correctCount += 1;
        score += points;
    }

    public void markWrong(String letter) {
        answeredLetters.add(letter);
        wrongCount += 1;
    }

    public void markTimedOut(String letter) {
        answeredLetters.add(letter);
        wrongCount += 1;
    }

    public double getAccuracy() {
        if (totalQuestions == 0) {
            return 0.0;
        }
        return (correctCount * 100.0) / totalQuestions;
    }

    public void complete() {
        completedAt = LocalDateTime.now();
    }
}
