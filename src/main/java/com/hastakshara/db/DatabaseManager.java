package com.hastakshara.db;

import com.hastakshara.model.GameSession;
import com.hastakshara.model.Gesture;
import com.hastakshara.model.Player;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:hastakshara.db";
    private static final DatabaseManager INSTANCE = new DatabaseManager();

    private DatabaseManager() {
    }

    public static DatabaseManager getInstance() {
        return INSTANCE;
    }

    public void initialize() {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS gestures (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        letter TEXT NOT NULL UNIQUE,
                        category TEXT NOT NULL,
                        image_path TEXT,
                        description TEXT NOT NULL,
                        hint TEXT NOT NULL,
                        difficulty_level INTEGER NOT NULL,
                        points INTEGER NOT NULL
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS players (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL UNIQUE,
                        total_score INTEGER NOT NULL DEFAULT 0,
                        games_played INTEGER NOT NULL DEFAULT 0,
                        best_score INTEGER NOT NULL DEFAULT 0,
                        last_played TEXT
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS game_sessions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        player_id INTEGER NOT NULL,
                        score INTEGER NOT NULL,
                        correct_count INTEGER NOT NULL,
                        wrong_count INTEGER NOT NULL,
                        total_questions INTEGER NOT NULL,
                        difficulty TEXT NOT NULL,
                        answered_letters TEXT NOT NULL,
                        completed_at TEXT NOT NULL,
                        FOREIGN KEY(player_id) REFERENCES players(id)
                    )
                    """);
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to initialize database", exception);
        }

        syncDefaultGestures();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void syncDefaultGestures() {
        List<Gesture<String>> defaultGestures = buildDefaultGestures();
        String upsertSql = """
                INSERT INTO gestures (letter, category, image_path, description, hint, difficulty_level, points)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(letter) DO UPDATE SET
                    category = excluded.category,
                    image_path = excluded.image_path,
                    description = excluded.description,
                    hint = excluded.hint,
                    difficulty_level = excluded.difficulty_level,
                    points = excluded.points
                """;
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(upsertSql)) {
            for (Gesture<String> gesture : defaultGestures) {
                preparedStatement.setString(1, gesture.getLetter());
                preparedStatement.setString(2, gesture.getCategory());
                preparedStatement.setString(3, gesture.getImagePath());
                preparedStatement.setString(4, gesture.getDescription());
                preparedStatement.setString(5, gesture.getHint());
                preparedStatement.setInt(6, gesture.getDifficultyLevel());
                preparedStatement.setInt(7, gesture.getPoints());
                preparedStatement.addBatch();
            }
            preparedStatement.executeBatch();
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to sync default gestures", exception);
        }
    }

    private List<Gesture<String>> buildDefaultGestures() {
        return List.of(
                new Gesture<>(0, "A", "Alphabet", "\u270A", "Closed fist with the thumb resting to the side.", "Looks compact and grounded.", 1, 10),
                new Gesture<>(0, "B", "Alphabet", "\uD83D\uDD90", "Open palm with fingers together and thumb folded across the palm.", "Think of a flat palm facing forward.", 1, 10),
                new Gesture<>(0, "C", "Alphabet", "\uD83E\uDEF6", "Curved hand forming the shape of the letter C.", "Imagine holding a small cup.", 1, 10),
                new Gesture<>(0, "D", "Alphabet", "\u261D", "Index finger points up while other fingers touch the thumb.", "One finger stands tall.", 1, 10),
                new Gesture<>(0, "E", "Alphabet", "\u270A", "Bent fingers touch the thumb, making a compact claw shape.", "All fingertips curl inward.", 1, 10),
                new Gesture<>(0, "F", "Alphabet", "\uD83D\uDC4C", "Thumb and index finger touch in a ring while the other fingers extend upward.", "Forms a circle at the bottom.", 1, 10),
                new Gesture<>(0, "G", "Alphabet", "\uD83D\uDC49", "Index finger and thumb extend sideways in parallel.", "A short horizontal line.", 1, 10),
                new Gesture<>(0, "H", "Alphabet", "\u270C", "Index and middle fingers extend together sideways.", "Two fingers make a narrow bridge.", 1, 10),
                new Gesture<>(0, "I", "Alphabet", "\uD83E\uDD19", "Little finger extends upward while other fingers stay closed.", "Only the smallest finger is raised.", 1, 10),
                new Gesture<>(0, "J", "Alphabet", "\uD83E\uDD19", "Little finger traces a J motion in the air.", "Starts like I, then moves.", 1, 10),
                new Gesture<>(0, "K", "Alphabet", "\u270C", "Index and middle fingers open upward from a thumb base.", "Looks like a V with thumb support.", 1, 10),
                new Gesture<>(0, "L", "Alphabet", "\uD83D\uDC46", "Index finger points up and thumb extends sideways.", "Forms an L corner.", 1, 10),
                new Gesture<>(0, "M", "Alphabet", "\u270A", "Thumb is tucked under three fingers.", "Three fingers cover the thumb.", 1, 10),
                new Gesture<>(0, "N", "Alphabet", "\u270A", "Thumb is tucked under two fingers.", "Two fingers cover the thumb.", 1, 10),
                new Gesture<>(0, "O", "Alphabet", "\uD83D\uDC4C", "Fingers and thumb touch to make a round O shape.", "A complete rounded loop.", 1, 10),
                new Gesture<>(0, "P", "Alphabet", "\uD83D\uDC47", "Like K but angled downward.", "A downward K-like shape.", 1, 10),
                new Gesture<>(0, "Q", "Alphabet", "\uD83D\uDC47", "Like G but angled downward.", "A downward pointer with thumb.", 1, 10),
                new Gesture<>(0, "R", "Alphabet", "\u270C", "Index and middle fingers cross while other fingers curl.", "Two fingers cross at the front.", 1, 10),
                new Gesture<>(0, "S", "Alphabet", "\u270A", "Closed fist with thumb across the front of the fingers.", "Looks like a firm fist.", 1, 10),
                new Gesture<>(0, "T", "Alphabet", "\uD83D\uDC4D", "Thumb is tucked between the index and middle fingers.", "Thumb peeks between two fingers.", 1, 10),
                new Gesture<>(0, "U", "Alphabet", "\u270C", "Index and middle fingers stay together and point upward.", "Two straight fingers, close together.", 1, 10),
                new Gesture<>(0, "V", "Alphabet", "\u270C", "Index and middle fingers spread apart upward.", "A clear V shape.", 1, 10),
                new Gesture<>(0, "W", "Alphabet", "\uD83D\uDD96", "Three fingers extend upward side by side.", "Three fingers form the shape.", 1, 10),
                new Gesture<>(0, "X", "Alphabet", "\u261D", "Index finger bends like a hook while the hand stays closed.", "A hooked pointer.", 1, 10),
                new Gesture<>(0, "Y", "Alphabet", "\uD83E\uDD19", "Thumb and little finger extend outward together.", "Looks like a call gesture.", 1, 10),
                new Gesture<>(0, "Z", "Alphabet", "\u261D", "Index finger traces a Z motion in the air.", "Draw the letter shape with one finger.", 1, 10),
                new Gesture<>(0, "HELLO", "Sentence", "\uD83D\uDC4B", "Open hand waves gently to greet someone.", "A friendly greeting to begin a conversation.", 2, 15),
                new Gesture<>(0, "THANK YOU", "Sentence", "\uD83D\uDE4F", "Hand moves outward from the chin with gratitude.", "Used when you want to show appreciation.", 2, 15),
                new Gesture<>(0, "GOOD MORNING", "Sentence", "\u2600", "A bright greeting sign used at the start of the day.", "Think sunrise and a smile.", 2, 15),
                new Gesture<>(0, "HOW ARE YOU", "Sentence", "\u2753", "A conversational sign asking about someone's wellbeing.", "A caring check-in question.", 2, 15),
                new Gesture<>(0, "PLEASE", "Sentence", "\uD83E\uDD7A", "A polite request sign used before asking for help or an object.", "Use it when asking kindly.", 2, 15),
                new Gesture<>(0, "SORRY", "Sentence", "\uD83D\uDC9B", "A gentle apology sign shown with care and respect.", "Use it after a mistake.", 2, 15),
                new Gesture<>(0, "I NEED HELP", "Sentence", "\uD83E\uDD1D", "One hand supports the other to ask for assistance.", "Think support and teamwork.", 2, 15),
                new Gesture<>(0, "WHAT IS YOUR NAME", "Sentence", "\uD83D\uDC64", "A question sign used to ask someone's name.", "Used at the start of making friends.", 2, 15),
                new Gesture<>(0, "I AM FINE", "Sentence", "\uD83D\uDE0A", "A calm positive sign that says everything is okay.", "A relaxed answer to a caring question.", 2, 15),
                new Gesture<>(0, "SEE YOU SOON", "Sentence", "\uD83D\uDC40", "A farewell sign that promises another meeting soon.", "A warm goodbye without sadness.", 2, 15),
                new Gesture<>(0, "GOOD AFTERNOON", "Conversation", "\uD83C\uDF1E", "A midday greeting sign used during class or playtime.", "Think of the warm afternoon sun.", 3, 20),
                new Gesture<>(0, "GOOD NIGHT", "Conversation", "\uD83C\uDF19", "A closing sign used before bedtime or the end of the day.", "Night sky and rest.", 3, 20),
                new Gesture<>(0, "NICE TO MEET YOU", "Conversation", "\uD83E\uDD1D", "A welcoming sign used when meeting someone new.", "Friendly introduction energy.", 3, 20),
                new Gesture<>(0, "WHERE IS THE CLASSROOM", "Conversation", "\uD83C\uDFEB", "A question sign used to find the learning space.", "Used when you need directions at school.", 3, 20),
                new Gesture<>(0, "I WANT WATER", "Conversation", "\uD83D\uDCA7", "A practical sign asking for water to drink.", "Think of a water drop.", 3, 20),
                new Gesture<>(0, "I LOVE LEARNING", "Conversation", "\u2764", "A joyful sign showing excitement about study and growth.", "Heart plus curiosity.", 3, 20),
                new Gesture<>(0, "LET US PLAY", "Conversation", "\uD83C\uDFB2", "An inviting sign to begin a game together.", "Friends, fun, and movement.", 3, 20),
                new Gesture<>(0, "CAN YOU HELP ME", "Conversation", "\uD83E\uDD1A", "A direct sign asking another person for support.", "Use it when you need assistance.", 3, 20),
                new Gesture<>(0, "THANK YOU VERY MUCH", "Conversation", "\uD83C\uDF89", "A bigger gratitude sign for warm heartfelt thanks.", "More gratitude than a simple thank you.", 3, 20),
                new Gesture<>(0, "HAVE A WONDERFUL DAY", "Conversation", "\u2728", "A cheerful closing sign wishing happiness and success.", "A sparkling wish for the day ahead.", 3, 20)
        );
    }

    public Player findOrCreatePlayer(String name) {
        String trimmedName = name == null ? "" : name.trim();
        if (trimmedName.isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be empty");
        }

        Player existing = findPlayerByName(trimmedName);
        if (existing != null) {
            return existing;
        }

        String sql = "INSERT INTO players (name, last_played) VALUES (?, ?)";
        LocalDateTime now = LocalDateTime.now();
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, trimmedName);
            preparedStatement.setString(2, now.toString());
            preparedStatement.executeUpdate();

            try (ResultSet keys = preparedStatement.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Player(keys.getInt(1), trimmedName, 0, 0, 0, now);
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to create player", exception);
        }
        throw new IllegalStateException("Failed to create player record");
    }

    public Player findPlayerByName(String name) {
        String sql = "SELECT * FROM players WHERE lower(name) = lower(?)";
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, name);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapPlayer(resultSet);
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to load player", exception);
        }
        return null;
    }

    public List<Gesture<String>> getAllGestures() {
        List<Gesture<String>> gestures = new ArrayList<>();
        String sql = "SELECT * FROM gestures ORDER BY difficulty_level, letter";
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                gestures.add(new Gesture<>(
                        resultSet.getInt("id"),
                        resultSet.getString("letter"),
                        resultSet.getString("category"),
                        resultSet.getString("image_path"),
                        resultSet.getString("description"),
                        resultSet.getString("hint"),
                        resultSet.getInt("difficulty_level"),
                        resultSet.getInt("points")
                ));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to fetch gestures", exception);
        }
        return gestures;
    }

    public List<Player> getTopPlayers(int limit) {
        List<Player> players = new ArrayList<>();
        String sql = """
                SELECT * FROM players
                ORDER BY best_score DESC, total_score DESC, games_played DESC, name ASC
                LIMIT ?
                """;
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, limit);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    players.add(mapPlayer(resultSet));
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to fetch leaderboard", exception);
        }
        return players;
    }

    public void saveCompletedSession(Player player, GameSession session) {
        String sessionSql = """
                INSERT INTO game_sessions
                (player_id, score, correct_count, wrong_count, total_questions, difficulty, answered_letters, completed_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String playerSql = """
                UPDATE players
                SET total_score = ?, games_played = ?, best_score = ?, last_played = ?
                WHERE id = ?
                """;

        player.recordScore(session.getScore());
        session.complete();

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement sessionStatement = connection.prepareStatement(sessionSql);
                 PreparedStatement playerStatement = connection.prepareStatement(playerSql)) {

                sessionStatement.setInt(1, player.getId());
                sessionStatement.setInt(2, session.getScore());
                sessionStatement.setInt(3, session.getCorrectCount());
                sessionStatement.setInt(4, session.getWrongCount());
                sessionStatement.setInt(5, session.getTotalQuestions());
                sessionStatement.setString(6, session.getDifficulty());
                sessionStatement.setString(7, String.join(",", session.getAnsweredLetters()));
                sessionStatement.setString(8, session.getCompletedAt().toString());
                sessionStatement.executeUpdate();

                playerStatement.setInt(1, player.getTotalScore());
                playerStatement.setInt(2, player.getGamesPlayed());
                playerStatement.setInt(3, player.getBestScore());
                playerStatement.setString(4, player.getLastPlayed().toString());
                playerStatement.setInt(5, player.getId());
                playerStatement.executeUpdate();

                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to save game session", exception);
        }
    }

    private Player mapPlayer(ResultSet resultSet) throws SQLException {
        String lastPlayedRaw = resultSet.getString("last_played");
        LocalDateTime lastPlayed = lastPlayedRaw == null || lastPlayedRaw.isBlank()
                ? LocalDateTime.now()
                : LocalDateTime.parse(lastPlayedRaw);
        return new Player(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getInt("total_score"),
                resultSet.getInt("games_played"),
                resultSet.getInt("best_score"),
                lastPlayed
        );
    }
}
