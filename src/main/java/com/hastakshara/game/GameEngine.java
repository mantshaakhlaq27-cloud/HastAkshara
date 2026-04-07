package com.hastakshara.game;

import com.hastakshara.model.GameSession;
import com.hastakshara.model.Gesture;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class GameEngine {

    public static final int QUESTION_COUNT = 10;
    private final Random random = new Random();
    private final GameSession session;
    private final List<Gesture<String>> questionPool;
    private int currentIndex;

    public GameEngine(List<Gesture<String>> allGestures, String difficulty, int playerId) {
        this.questionPool = buildQuestionPool(allGestures, difficulty);
        this.session = new GameSession(playerId, difficulty, questionPool.size());
        this.currentIndex = 0;
    }

    private List<Gesture<String>> buildQuestionPool(List<Gesture<String>> allGestures, String difficulty) {
        int targetDifficulty = switch (difficulty.toUpperCase()) {
            case "EASY" -> 1;
            case "MEDIUM" -> 2;
            default -> 3;
        };

        List<Gesture<String>> filtered = new ArrayList<>();
        for (Gesture<String> gesture : allGestures) {
            if (gesture.getDifficultyLevel() == targetDifficulty) {
                filtered.add(gesture);
            }
        }
        Collections.shuffle(filtered, random);
        if (filtered.size() > QUESTION_COUNT) {
            return new ArrayList<>(filtered.subList(0, QUESTION_COUNT));
        }
        return filtered;
    }

    public GameSession getSession() {
        return session;
    }

    public boolean hasNextQuestion() {
        return currentIndex < questionPool.size();
    }

    public Gesture<String> getCurrentQuestion() {
        if (!hasNextQuestion()) {
            return null;
        }
        return questionPool.get(currentIndex);
    }

    public int getCurrentQuestionNumber() {
        return Math.min(currentIndex + 1, questionPool.size());
    }

    public List<String> getOptionsForCurrentQuestion(List<Gesture<String>> allGestures) {
        Gesture<String> current = getCurrentQuestion();
        if (current == null) {
            return List.of();
        }

        Set<String> options = new LinkedHashSet<>();
        options.add(current.getLetter());

        List<String> distractors = new ArrayList<>();
        for (Gesture<String> gesture : allGestures) {
            if (gesture.getDifficultyLevel() == current.getDifficultyLevel()
                    && !gesture.getLetter().equals(current.getLetter())) {
                distractors.add(gesture.getLetter());
            }
        }
        Collections.shuffle(distractors, random);
        for (String option : distractors) {
            if (options.size() >= 4) {
                break;
            }
            options.add(option);
        }

        List<String> shuffled = new ArrayList<>(options);
        Collections.shuffle(shuffled, random);
        return shuffled;
    }

    public boolean answerCurrentQuestion(String selectedLetter) {
        Gesture<String> current = getCurrentQuestion();
        if (current == null) {
            return false;
        }

        boolean correct = current.getLetter().equalsIgnoreCase(selectedLetter);
        if (correct) {
            session.markCorrect(current.getLetter(), current.getPoints());
        } else {
            session.markWrong(current.getLetter());
        }
        currentIndex += 1;
        return correct;
    }

    public void timeoutCurrentQuestion() {
        Gesture<String> current = getCurrentQuestion();
        if (current == null) {
            return;
        }
        session.markTimedOut(current.getLetter());
        currentIndex += 1;
    }

    public double getProgress() {
        if (questionPool.isEmpty()) {
            return 0.0;
        }
        return Math.min(1.0, currentIndex / (double) questionPool.size());
    }
}
