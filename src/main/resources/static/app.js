const screens = {
    splash: document.getElementById("screen-splash"),
    home: document.getElementById("screen-home"),
    learn: document.getElementById("screen-learn"),
    ready: document.getElementById("screen-ready"),
    game: document.getElementById("screen-game"),
    result: document.getElementById("screen-result")
};

const state = {
    currentDifficulty: null,
    timerId: null,
    timeRemaining: 15,
    awaitingTransition: false,
    lessonCards: [],
    lessonIndex: 0,
    labelVisible: true
};

const themeByCategory = {
    Alphabet: "theme-sun",
    Sentence: "theme-sky",
    Conversation: "theme-berry"
};

const toast = document.getElementById("toast");
const loginForm = document.getElementById("login-form");
const playerNameInput = document.getElementById("player-name");
const welcomeTitle = document.getElementById("welcome-title");
const homeStats = document.getElementById("home-stats");
const learningPrompt = document.getElementById("learning-prompt");
const leaderboardList = document.getElementById("leaderboard-list");
const learnButtons = document.querySelectorAll(".learn-btn");

const difficultyLabel = document.getElementById("difficulty-label");
const questionCounter = document.getElementById("question-counter");
const quizCategory = document.getElementById("quiz-category");
const scoreLabel = document.getElementById("score-label");
const timerLabel = document.getElementById("timer-label");
const progressFill = document.getElementById("progress-fill");
const quizCueCard = document.getElementById("quiz-cue-card");
const quizCueShape = document.getElementById("quiz-cue-shape");
const quizCueArrow = document.getElementById("quiz-cue-arrow");
const quizCuePalm = document.getElementById("quiz-cue-palm");
const quizCueMotion = document.getElementById("quiz-cue-motion");
const questionDescription = document.getElementById("question-description");
const questionHint = document.getElementById("question-hint");
const quizHandshape = document.getElementById("quiz-handshape");
const quizMovement = document.getElementById("quiz-movement");
const quizPracticeNote = document.getElementById("quiz-practice-note");
const quizSteps = document.getElementById("quiz-steps");
const feedback = document.getElementById("feedback");
const optionsGrid = document.getElementById("options-grid");

const resultScore = document.getElementById("result-score");
const resultStats = document.getElementById("result-stats");
const resultMessage = document.getElementById("result-message");
const playAgainButton = document.getElementById("play-again");
const goHomeButton = document.getElementById("go-home");

const learnDifficulty = document.getElementById("learn-difficulty");
const learnProgressText = document.getElementById("learn-progress-text");
const learnProgressFill = document.getElementById("learn-progress-fill");
const learnDots = document.getElementById("learn-dots");
const learnCategory = document.getElementById("learn-category");
const learnPoints = document.getElementById("learn-points");
const learnLetter = document.getElementById("learn-letter");
const learnCueCard = document.getElementById("learn-cue-card");
const learnCueShape = document.getElementById("learn-cue-shape");
const learnCueArrow = document.getElementById("learn-cue-arrow");
const learnCuePalm = document.getElementById("learn-cue-palm");
const learnCueMotion = document.getElementById("learn-cue-motion");
const learnDescription = document.getElementById("learn-description");
const learnHint = document.getElementById("learn-hint");
const learnHandshape = document.getElementById("learn-handshape");
const learnMovement = document.getElementById("learn-movement");
const learnPracticeNote = document.getElementById("learn-practice-note");
const learnSteps = document.getElementById("learn-steps");
const toggleLetterButton = document.getElementById("toggle-letter");
const celebrateCardButton = document.getElementById("celebrate-card");
const prevCardButton = document.getElementById("prev-card");
const nextCardButton = document.getElementById("next-card");
const backHomeButton = document.getElementById("back-home");
const readyTitle = document.getElementById("ready-title");
const readyText = document.getElementById("ready-text");
const startQuizAfterLearningButton = document.getElementById("start-quiz-after-learning");
const reviewLearningButton = document.getElementById("review-learning");

function showScreen(name) {
    Object.values(screens).forEach((screen) => screen.classList.remove("active"));
    screens[name].classList.add("active");
}

function showToast(message) {
    toast.textContent = message;
    toast.classList.remove("hidden");
    clearTimeout(showToast.timer);
    showToast.timer = setTimeout(() => toast.classList.add("hidden"), 2800);
}

async function api(path, method = "GET", body = null) {
    const options = { method, headers: {} };
    if (body) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(body);
    }

    const response = await fetch(path, options);
    if (!response.ok) {
        let message = "Request failed";
        try {
            const error = await response.json();
            message = error.message || error.error || message;
        } catch (ignored) {
        }
        throw new Error(message);
    }
    return response.json();
}

function renderLeaderboard(entries) {
    leaderboardList.innerHTML = "";
    if (!entries.length) {
        leaderboardList.innerHTML = "<p class='subtitle'>No scores yet. Start the first session.</p>";
        return;
    }

    entries.forEach((entry, index) => {
        const row = document.createElement("div");
        row.className = "leaderboard-item";
        row.innerHTML = `
            <div>
                <strong>#${index + 1} ${entry.name}</strong>
                <span class="subtitle">Games played: ${entry.gamesPlayed}</span>
            </div>
            <strong>Best ${entry.bestScore}</strong>
        `;
        leaderboardList.appendChild(row);
    });
}

function renderHome(data) {
    welcomeTitle.textContent = `Welcome, ${data.playerName}`;
    homeStats.textContent = `Best score: ${data.bestScore} | Games played: ${data.gamesPlayed}`;
    learningPrompt.textContent = data.learningPrompt;
    renderLeaderboard(data.leaderboard);
    showScreen("home");
}

function clearTimer() {
    if (state.timerId) {
        clearInterval(state.timerId);
        state.timerId = null;
    }
}

function startTimer() {
    clearTimer();
    state.timeRemaining = 15;
    timerLabel.textContent = `Timer: ${state.timeRemaining}s`;
    state.timerId = setInterval(async () => {
        state.timeRemaining -= 1;
        timerLabel.textContent = `Timer: ${state.timeRemaining}s`;
        if (state.timeRemaining <= 0 && !state.awaitingTransition) {
            state.awaitingTransition = true;
            clearTimer();
            try {
                const result = await api("/api/game/timeout", "POST");
                await handleTurnResult(result);
            } catch (error) {
                showToast(error.message);
                state.awaitingTransition = false;
            }
        }
    }, 1000);
}

function setOptionsDisabled(disabled) {
    document.querySelectorAll(".option-btn").forEach((button) => {
        button.disabled = disabled;
    });
}

function getThemeClass(category) {
    return themeByCategory[category] || "theme-mint";
}

function extractPalmDirection(movementText) {
    const lower = (movementText || "").toLowerCase();
    if (lower.includes("outward")) {
        return "Palm forward";
    }
    if (lower.includes("up")) {
        return "Palm up";
    }
    if (lower.includes("down")) {
        return "Palm down";
    }
    if (lower.includes("side")) {
        return "Palm sideways";
    }
    return "Palm neutral";
}

function renderSteps(element, steps) {
    element.innerHTML = "";
    (steps || []).forEach((step) => {
        const item = document.createElement("li");
        item.textContent = step;
        element.appendChild(item);
    });
}

function renderQuestion(question) {
    state.awaitingTransition = false;
    difficultyLabel.textContent = question.difficulty;
    questionCounter.textContent = `Question ${question.questionNumber} / ${question.totalQuestions}`;
    quizCategory.textContent = `${question.category} sign quiz`;
    scoreLabel.textContent = `Score: ${question.score}`;
    progressFill.style.width =
        `${Math.max(question.progress * 100, ((question.questionNumber - 1) / question.totalQuestions) * 100)}%`;
    quizCueCard.className = `cue-card ${getThemeClass(question.category)}`;
    quizCueShape.textContent = question.handshapeTitle;
    quizCueArrow.textContent = question.movement;
    quizCuePalm.textContent = extractPalmDirection(question.movement);
    quizCueMotion.textContent = question.steps && question.steps.length > 0 ? question.steps[0] : "Repeat slowly";
    questionDescription.textContent = question.description;
    questionHint.textContent = question.hint;
    quizHandshape.textContent = question.handshapeTitle;
    quizMovement.textContent = question.movement;
    quizPracticeNote.textContent = question.practiceNote;
    renderSteps(quizSteps, question.steps);
    feedback.textContent = "";
    feedback.className = "feedback";
    optionsGrid.innerHTML = "";

    question.options.forEach((option) => {
        const button = document.createElement("button");
        button.className = "option-btn";
        button.textContent = option;
        button.addEventListener("click", async () => {
            if (state.awaitingTransition) {
                return;
            }
            state.awaitingTransition = true;
            setOptionsDisabled(true);
            clearTimer();
            try {
                const result = await api("/api/game/answer", "POST", { answer: option });
                await handleTurnResult(result);
            } catch (error) {
                showToast(error.message);
                state.awaitingTransition = false;
                setOptionsDisabled(false);
            }
        });
        optionsGrid.appendChild(button);
    });

    showScreen("game");
    startTimer();
}

async function handleTurnResult(result) {
    feedback.textContent = result.feedback;
    feedback.className = `feedback ${result.correct ? "success" : "error"}`;
    scoreLabel.textContent = `Score: ${result.score}`;

    if (result.completed) {
        progressFill.style.width = "100%";
        setTimeout(() => renderResult(result.result), 1100);
        return;
    }

    setTimeout(() => renderQuestion(result.nextQuestion), 1100);
}

function renderResult(result) {
    clearTimer();
    resultScore.textContent = `Final Score: ${result.score}`;
    resultStats.textContent =
        `Correct: ${result.correctAnswers} | Wrong: ${result.wrongAnswers} | Accuracy: ${result.accuracy.toFixed(1)}%`;
    resultMessage.textContent = result.message;
    showScreen("result");
}

function launchLearning(data) {
    state.currentDifficulty = data.difficulty;
    state.lessonCards = data.cards;
    state.lessonIndex = 0;
    state.labelVisible = true;
    renderLessonCard();
    showScreen("learn");
}

function renderLessonDots() {
    learnDots.innerHTML = "";
    state.lessonCards.forEach((_, index) => {
        const dot = document.createElement("span");
        dot.className = `lesson-dot${index === state.lessonIndex ? " active-dot" : ""}`;
        learnDots.appendChild(dot);
    });
}

function renderLessonCard() {
    const card = state.lessonCards[state.lessonIndex];
    if (!card) {
        return;
    }

    learnDifficulty.textContent = state.currentDifficulty;
    learnProgressText.textContent = `Card ${state.lessonIndex + 1} of ${state.lessonCards.length}`;
    learnProgressFill.style.width = `${((state.lessonIndex + 1) / state.lessonCards.length) * 100}%`;
    learnCategory.textContent = card.category;
    learnPoints.textContent = `${card.points} smile points`;
    learnLetter.textContent = state.labelVisible ? card.letter : "?";
    learnLetter.className = card.letter.length > 12 ? "long-answer" : "";
    learnCueCard.className = `cue-card ${getThemeClass(card.category)}`;
    learnCueShape.textContent = card.handshapeTitle;
    learnCueArrow.textContent = card.movement;
    learnCuePalm.textContent = extractPalmDirection(card.movement);
    learnCueMotion.textContent = card.steps && card.steps.length > 0 ? card.steps[0] : "Repeat slowly";
    learnDescription.textContent = card.description;
    learnHint.textContent = card.hint;
    learnHandshape.textContent = card.handshapeTitle;
    learnMovement.textContent = card.movement;
    learnPracticeNote.textContent = card.practiceNote;
    renderSteps(learnSteps, card.steps);
    toggleLetterButton.textContent = state.labelVisible ? "Hide Answer" : "Show Answer";
    prevCardButton.disabled = state.lessonIndex === 0;
    nextCardButton.textContent = state.lessonIndex === state.lessonCards.length - 1 ? "Finish Learning" : "Next Sign";
    renderLessonDots();
}

function celebrateLesson() {
    document.body.classList.add("mini-celebration");
    showToast("Nice work. Practice makes memory stronger.");
    setTimeout(() => document.body.classList.remove("mini-celebration"), 700);
}

async function startQuiz() {
    try {
        const question = await api("/api/game/start", "POST", { difficulty: state.currentDifficulty });
        renderQuestion(question);
    } catch (error) {
        showToast(error.message);
    }
}

loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        const data = await api("/api/player/login", "POST", { name: playerNameInput.value });
        renderHome(data);
    } catch (error) {
        showToast(error.message);
    }
});

learnButtons.forEach((button) => {
    button.addEventListener("click", async () => {
        try {
            const difficulty = button.dataset.difficulty;
            const data = await api(`/api/learn/content?difficulty=${encodeURIComponent(difficulty)}`);
            launchLearning(data);
        } catch (error) {
            showToast(error.message);
        }
    });
});

toggleLetterButton.addEventListener("click", () => {
    state.labelVisible = !state.labelVisible;
    renderLessonCard();
});

celebrateCardButton.addEventListener("click", celebrateLesson);

prevCardButton.addEventListener("click", () => {
    if (state.lessonIndex > 0) {
        state.lessonIndex -= 1;
        state.labelVisible = true;
        renderLessonCard();
    }
});

nextCardButton.addEventListener("click", () => {
    if (state.lessonIndex < state.lessonCards.length - 1) {
        state.lessonIndex += 1;
        state.labelVisible = true;
        renderLessonCard();
        return;
    }

    readyTitle.textContent = `${state.currentDifficulty} lesson complete`;
    readyText.textContent =
        `You studied ${state.lessonCards.length} ${state.currentDifficulty === "EASY" ? "alphabet signs" :
            state.currentDifficulty === "MEDIUM" ? "sentence signs" : "advanced phrase signs"}. Now answer the quiz by looking at the sign cue first.`;
    showScreen("ready");
});

backHomeButton.addEventListener("click", async () => {
    try {
        const data = await api("/api/player/home");
        renderHome(data);
    } catch (error) {
        showToast(error.message);
    }
});

reviewLearningButton.addEventListener("click", () => {
    showScreen("learn");
});

startQuizAfterLearningButton.addEventListener("click", startQuiz);

playAgainButton.addEventListener("click", async () => {
    if (!state.currentDifficulty) {
        showToast("Choose a learning path first.");
        return;
    }
    try {
        const data = await api(`/api/learn/content?difficulty=${encodeURIComponent(state.currentDifficulty)}`);
        launchLearning(data);
    } catch (error) {
        showToast(error.message);
    }
});

goHomeButton.addEventListener("click", async () => {
    try {
        const data = await api("/api/player/home");
        renderHome(data);
    } catch (error) {
        showToast(error.message);
    }
});
