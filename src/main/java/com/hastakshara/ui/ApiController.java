package com.hastakshara.ui;

import com.hastakshara.db.DatabaseManager;
import com.hastakshara.game.GameEngine;
import com.hastakshara.model.GameSession;
import com.hastakshara.model.Gesture;
import com.hastakshara.model.Player;
import com.hastakshara.util.SessionKeys;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final DatabaseManager databaseManager = DatabaseManager.getInstance();
    private static final Map<String, SignGuide> SIGN_GUIDES = Map.ofEntries(
            Map.entry("A", new SignGuide("Closed fist", "Hold still", "Make a compact fist and keep the thumb relaxed at the side.",
                    List.of("Close all fingers into a fist.", "Rest the thumb along the side of the fist.", "Keep the palm facing forward."))),
            Map.entry("B", new SignGuide("Flat palm", "Hold still", "Keep all fingers together to make a flat wall shape.",
                    List.of("Open the palm fully.", "Keep all four fingers straight and touching.", "Fold the thumb across the palm."))),
            Map.entry("C", new SignGuide("Curved hand", "Hold still", "Curve the hand like you are holding a cup.",
                    List.of("Open the hand softly.", "Curve fingers and thumb into a round shape.", "Leave a visible gap in the center."))),
            Map.entry("HELLO", new SignGuide("Open wave", "Small outward wave", "Use a friendly wave near the forehead or side of the face.",
                    List.of("Raise the open hand near the temple.", "Face the palm outward.", "Move the hand in a short wave."))),
            Map.entry("THANK YOU", new SignGuide("Flat hand from chin", "Move outward", "Start near the chin and send the hand away politely.",
                    List.of("Place fingertips near the chin.", "Keep the hand flat and relaxed.", "Move the hand forward and slightly down."))),
            Map.entry("GOOD MORNING", new SignGuide("Sunrise greeting", "Lift upward", "Combine a positive greeting feeling with a sunrise motion.",
                    List.of("Start with a relaxed hand near chest level.", "Move the hand upward like the sun rising.", "Finish with an open friendly palm."))),
            Map.entry("HOW ARE YOU", new SignGuide("Question shape", "Gentle outward turn", "Use a questioning expression and soft movement.",
                    List.of("Hold both hands comfortably in front.", "Turn the questioning hand slightly outward.", "Keep the face expressive and curious."))),
            Map.entry("PLEASE", new SignGuide("Request hand", "Slow circular motion", "Use a calm circular motion to signal a polite request.",
                    List.of("Place the open palm on the chest area.", "Move it in a small smooth circle.", "Keep the movement gentle and respectful."))),
            Map.entry("SORRY", new SignGuide("Apology fist", "Small circular motion", "Use a closed hand with a soft apologetic expression.",
                    List.of("Make a relaxed fist.", "Place it near the chest.", "Move it in a small circle."))),
            Map.entry("I NEED HELP", new SignGuide("Support hands", "Lift together", "Show one hand supporting the other to express help.",
                    List.of("Open the lower hand like a base.", "Place the helping hand above it.", "Lift both hands slightly upward together."))),
            Map.entry("WHAT IS YOUR NAME", new SignGuide("Question and identify", "Point then ask", "Point kindly and add a questioning motion.",
                    List.of("Point gently toward the other person.", "Bring hands into a question pose.", "Finish with a small asking movement."))),
            Map.entry("I AM FINE", new SignGuide("Calm answer", "Settle downward", "Use a relaxed sign that ends in a steady position.",
                    List.of("Start near the chest.", "Move the answering hand outward slightly.", "Finish calmly to show everything is okay."))),
            Map.entry("SEE YOU SOON", new SignGuide("Look and point", "Point ahead", "Use the eyes and forward pointing idea together.",
                    List.of("Gesture from the eyes outward.", "Point gently ahead.", "Finish with a warm expression."))),
            Map.entry("GOOD AFTERNOON", new SignGuide("High sun greeting", "Arc to side", "Show the idea of the afternoon sun crossing the sky.",
                    List.of("Begin with an open hand in front.", "Arc the hand slightly to the side.", "End with a greeting posture."))),
            Map.entry("GOOD NIGHT", new SignGuide("Night closing", "Lower and close", "Use a settling motion like the day is ending.",
                    List.of("Start with one open hand high.", "Lower it gently toward the other hand.", "Finish with a calm resting pose."))),
            Map.entry("NICE TO MEET YOU", new SignGuide("Meeting hands", "Bring together", "Use a welcoming joining motion.",
                    List.of("Hold both hands comfortably in front.", "Bring them toward each other.", "Finish with a warm smile."))),
            Map.entry("WHERE IS THE CLASSROOM", new SignGuide("Find a place", "Question sweep", "Use a location-seeking sweep with a questioning finish.",
                    List.of("Point to the area around you.", "Sweep the hand lightly side to side.", "End with a questioning pose."))),
            Map.entry("I WANT WATER", new SignGuide("Request and drink", "Bring toward mouth", "Show desire first, then water near the mouth area.",
                    List.of("Use a wanting gesture near the chest.", "Switch to a water handshape.", "Move it toward the mouth."))),
            Map.entry("I LOVE LEARNING", new SignGuide("Heart to study", "Bring inward", "Show love first, then connect it to learning.",
                    List.of("Cross hands or touch near the heart.", "Move to a study or book-like gesture.", "Finish with an excited expression."))),
            Map.entry("LET US PLAY", new SignGuide("Invite together", "Open outward", "Use an inviting motion that opens toward the group.",
                    List.of("Point to yourself and others together.", "Open both hands outward.", "Finish with playful energy."))),
            Map.entry("CAN YOU HELP ME", new SignGuide("Ask for help", "Offer and lift", "Offer the need outward and lift into a help sign.",
                    List.of("Point politely to the other person.", "Show the request with open hands.", "Lift into a help gesture."))),
            Map.entry("THANK YOU VERY MUCH", new SignGuide("Strong gratitude", "Longer outward motion", "Use the thank-you movement with more warmth and emphasis.",
                    List.of("Start from the chin as in thank you.", "Move the hand farther outward.", "Use a bigger grateful expression."))),
            Map.entry("HAVE A WONDERFUL DAY", new SignGuide("Warm wish", "Open and brighten", "Open the hands outward like sending a good wish.",
                    List.of("Start with hands near the chest.", "Open them outward gently.", "Finish with a bright happy expression.")))
    );

    @PostMapping("/player/login")
    public HomeResponse login(@RequestBody LoginRequest request, HttpSession session) {
        String name = request.name() == null ? "" : request.name().trim();
        if (name.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        }

        Player player = databaseManager.findOrCreatePlayer(name);
        session.setAttribute(SessionKeys.PLAYER, player);
        session.removeAttribute(SessionKeys.GAME_ENGINE);
        session.removeAttribute(SessionKeys.LAST_SESSION);
        return buildHomeResponse(player);
    }

    @GetMapping("/player/home")
    public HomeResponse home(HttpSession session) {
        Player player = requirePlayer(session);
        Player refreshed = databaseManager.findPlayerByName(player.getName());
        session.setAttribute(SessionKeys.PLAYER, refreshed);
        return buildHomeResponse(refreshed);
    }

    @PostMapping("/game/start")
    public QuestionResponse startGame(@RequestBody DifficultyRequest request, HttpSession session) {
        Player player = requirePlayer(session);
        String difficulty = normalizeDifficulty(request.difficulty());
        GameEngine gameEngine = new GameEngine(databaseManager.getAllGestures(), difficulty, player.getId());
        if (!gameEngine.hasNextQuestion()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No questions available for this difficulty");
        }
        session.setAttribute(SessionKeys.GAME_ENGINE, gameEngine);
        session.removeAttribute(SessionKeys.LAST_SESSION);
        return buildQuestionResponse(gameEngine);
    }

    @GetMapping("/game/current")
    public QuestionResponse currentQuestion(HttpSession session) {
        return buildQuestionResponse(requireGame(session));
    }

    @GetMapping("/learn/content")
    public LearnResponse learnContent(@RequestParam String difficulty, HttpSession session) {
        requirePlayer(session);
        String normalizedDifficulty = normalizeDifficulty(difficulty);
        List<LearnCard> cards = filterGesturesByDifficulty(normalizedDifficulty).stream()
                .map(gesture -> {
                    SignGuide guide = guideFor(gesture);
                    return new LearnCard(
                            gesture.getLetter(),
                            gesture.getCategory(),
                            gesture.getImagePath(),
                            gesture.getDescription(),
                            gesture.getHint(),
                            gesture.getDifficultyLevel(),
                            gesture.getPoints(),
                            guide.handshapeTitle(),
                            guide.movement(),
                            guide.practiceNote(),
                            guide.steps()
                    );
                })
                .toList();
        return new LearnResponse(normalizedDifficulty, cards);
    }

    @PostMapping("/game/answer")
    public AnswerResponse answer(@RequestBody AnswerRequest request, HttpSession session) {
        GameEngine gameEngine = requireGame(session);
        String answer = request.answer() == null ? "" : request.answer().trim();
        if (answer.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Answer is required");
        }

        boolean correct = gameEngine.answerCurrentQuestion(answer);
        return finishTurn(session, gameEngine, correct
                ? "Correct. Strong recall."
                : "Not this one. Keep tracking the hand shape.", correct);
    }

    @PostMapping("/game/timeout")
    public AnswerResponse timeout(HttpSession session) {
        GameEngine gameEngine = requireGame(session);
        gameEngine.timeoutCurrentQuestion();
        return finishTurn(session, gameEngine, "Time is up. Focus on the hint and shape cues.", false);
    }

    @GetMapping("/game/result")
    public ResultResponse result(HttpSession session) {
        GameSession gameSession = (GameSession) session.getAttribute(SessionKeys.LAST_SESSION);
        if (gameSession == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No completed game session found");
        }
        return buildResultResponse(gameSession);
    }

    private AnswerResponse finishTurn(HttpSession session, GameEngine gameEngine, String feedback, boolean correct) {
        if (!gameEngine.hasNextQuestion()) {
            Player player = requirePlayer(session);
            databaseManager.saveCompletedSession(player, gameEngine.getSession());
            session.setAttribute(SessionKeys.PLAYER, databaseManager.findPlayerByName(player.getName()));
            session.removeAttribute(SessionKeys.GAME_ENGINE);
            session.setAttribute(SessionKeys.LAST_SESSION, gameEngine.getSession());
            return new AnswerResponse(correct, feedback, gameEngine.getSession().getScore(), true, null,
                    buildResultResponse(gameEngine.getSession()));
        }

        return new AnswerResponse(correct, feedback, gameEngine.getSession().getScore(), false,
                buildQuestionResponse(gameEngine), null);
    }

    private HomeResponse buildHomeResponse(Player player) {
        List<LeaderboardEntry> leaderboard = databaseManager.getTopPlayers(5).stream()
                .map(topPlayer -> new LeaderboardEntry(topPlayer.getName(), topPlayer.getBestScore(), topPlayer.getGamesPlayed()))
                .toList();
        return new HomeResponse(
                player.getName(),
                player.getBestScore(),
                player.getGamesPlayed(),
                "Level 1 teaches alphabets, Level 2 teaches useful sentences, and Level 3 teaches advanced daily phrases.",
                leaderboard
        );
    }

    private QuestionResponse buildQuestionResponse(GameEngine gameEngine) {
        Gesture<String> gesture = gameEngine.getCurrentQuestion();
        if (gesture == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No active question");
        }
        SignGuide guide = guideFor(gesture);
        return new QuestionResponse(
                gameEngine.getSession().getDifficulty(),
                gameEngine.getCurrentQuestionNumber(),
                gameEngine.getSession().getTotalQuestions(),
                gameEngine.getSession().getScore(),
                gameEngine.getProgress(),
                gesture.getCategory(),
                gesture.getLetter(),
                gesture.getImagePath(),
                gesture.getDescription(),
                gesture.getHint(),
                guide.handshapeTitle(),
                guide.movement(),
                guide.practiceNote(),
                guide.steps(),
                gameEngine.getOptionsForCurrentQuestion(databaseManager.getAllGestures())
        );
    }

    private ResultResponse buildResultResponse(GameSession session) {
        double accuracy = session.getAccuracy();
        String message;
        if (accuracy >= 85) {
            message = "Excellent work. Your sign-letter recognition is becoming quick and precise.";
        } else if (accuracy >= 60) {
            message = "Good progress. You are building strong pattern memory across the hand shapes.";
        } else {
            message = "Keep practicing. Focus on the hints and compare compact shapes versus open palm forms.";
        }
        return new ResultResponse(
                session.getDifficulty(),
                session.getScore(),
                session.getCorrectCount(),
                session.getWrongCount(),
                session.getTotalQuestions(),
                accuracy,
                message,
                session.getAnsweredLetters()
        );
    }

    private List<Gesture<String>> filterGesturesByDifficulty(String difficulty) {
        int targetDifficulty = switch (difficulty) {
            case "EASY" -> 1;
            case "MEDIUM" -> 2;
            default -> 3;
        };

        List<Gesture<String>> filtered = new ArrayList<>();
        for (Gesture<String> gesture : databaseManager.getAllGestures()) {
            if (gesture.getDifficultyLevel() == targetDifficulty) {
                filtered.add(gesture);
            }
        }
        return filtered;
    }

    private SignGuide guideFor(Gesture<String> gesture) {
        SignGuide guide = SIGN_GUIDES.get(gesture.getLetter());
        if (guide != null) {
            return guide;
        }
        return new SignGuide(
                "Study the handshape",
                "Move gently",
                "Watch the overall shape first, then copy the motion slowly.",
                List.of(
                        "Notice the finger position.",
                        "Match the palm direction.",
                        "Repeat the movement slowly two or three times."
                )
        );
    }

    private Player requirePlayer(HttpSession session) {
        Player player = (Player) session.getAttribute(SessionKeys.PLAYER);
        if (player == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please start by entering your name");
        }
        return player;
    }

    private GameEngine requireGame(HttpSession session) {
        GameEngine gameEngine = (GameEngine) session.getAttribute(SessionKeys.GAME_ENGINE);
        if (gameEngine == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No active game found");
        }
        return gameEngine;
    }

    private String normalizeDifficulty(String difficulty) {
        String normalized = difficulty == null ? "" : difficulty.trim().toUpperCase();
        if (!Map.of("EASY", true, "MEDIUM", true, "HARD", true).containsKey(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Difficulty must be EASY, MEDIUM, or HARD");
        }
        return normalized;
    }

    public record LoginRequest(@NotBlank String name) {
    }

    public record DifficultyRequest(@NotBlank String difficulty) {
    }

    public record AnswerRequest(@NotBlank String answer) {
    }

    public record LeaderboardEntry(String name, int bestScore, int gamesPlayed) {
    }

    public record HomeResponse(String playerName, int bestScore, int gamesPlayed,
                               String learningPrompt, List<LeaderboardEntry> leaderboard) {
    }

    public record LearnCard(String letter, String category, String visualCue, String description, String hint,
                            int difficultyLevel, int points, String handshapeTitle, String movement,
                            String practiceNote, List<String> steps) {
    }

    public record LearnResponse(String difficulty, List<LearnCard> cards) {
    }

    public record QuestionResponse(String difficulty, int questionNumber, int totalQuestions, int score,
                                   double progress, String category, String answerLabel, String visualCue,
                                   String description, String hint, String handshapeTitle, String movement,
                                   String practiceNote, List<String> steps, List<String> options) {
    }

    public record AnswerResponse(boolean correct, String feedback, int score, boolean completed,
                                 QuestionResponse nextQuestion, ResultResponse result) {
    }

    public record ResultResponse(String difficulty, int score, int correctAnswers, int wrongAnswers,
                                 int totalQuestions, double accuracy, String message, List<String> answeredLetters) {
    }

    public record SignGuide(String handshapeTitle, String movement, String practiceNote, List<String> steps) {
    }
}
