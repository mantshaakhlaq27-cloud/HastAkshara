package com.hastakshara.model;

import java.time.LocalDateTime;

public class Player {

    private final int id;
    private final String name;
    private int totalScore;
    private int gamesPlayed;
    private int bestScore;
    private LocalDateTime lastPlayed;

    public Player(int id, String name, int totalScore, int gamesPlayed, int bestScore, LocalDateTime lastPlayed) {
        this.id = id;
        this.name = name;
        this.totalScore = totalScore;
        this.gamesPlayed = gamesPlayed;
        this.bestScore = bestScore;
        this.lastPlayed = lastPlayed;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public int getBestScore() {
        return bestScore;
    }

    public LocalDateTime getLastPlayed() {
        return lastPlayed;
    }

    public void recordScore(int score) {
        totalScore += score;
        gamesPlayed += 1;
        bestScore = Math.max(bestScore, score);
        lastPlayed = LocalDateTime.now();
    }
}
