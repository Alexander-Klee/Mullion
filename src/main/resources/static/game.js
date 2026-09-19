
class GameUIElements {
    stateQueue = [];

    constructor() {
        this.gameContainer = document.getElementById("gameContainer");
        if (!this.gameContainer) {
            console.error("The game container is missing.");
        }

        // add every html tag with the 'data-ref' attribute set as a js element
        this.gameContainer.querySelectorAll("[data-ref]").forEach(el => {
            this[el.dataset.ref] = el;
        });

        this.requireUiElements([
            "inputPlayerName",
            "createGameButton",
            "inputGameId",
            "joinGameButton",
            "gameIdDisplay",
            "readyGameButton",
            "playerList",
            "hintLowDescription",
            "hintHighDescription",
            "hintTarget",
            "hintInput",
            "submitHintButton",
            "guessLowDescription",
            "guessHighDescription",
            "guessHint",
            "guessInput",
            "submitGuessButton",
            "scoreDisplay",
            "targetDisplay",
            "scoreList",
            "nextRoundButton",
            "gameoverScoreDisplay"
        ]);
    }

    requireUiElements(requiredElements) {
        const missing = requiredElements.filter(key => !this[key]);
        if (missing.length > 0) {
            throw new Error(`Missing required UI elements: ${missing.join(", ")}`);
        }
    }

    updatePlayerList(players) {
        this.players = players;

        // Clear
        this.playerList.innerHTML = "";

        // Add each player to the list
        players.forEach((player) => {
            const li = document.createElement("li");
            li.textContent = player.name;
            this.playerList.appendChild(li);
        });
    }

    setUIState(state) {
        const currentState = this.gameContainer.dataset.state;

        // this might skip a state! (but it was probably a state the user didnt need)
        if (currentState === "score" && this.stateQueue.length === 0) {
            this.stateQueue.push(state)
            return
        }
        this.gameContainer.dataset.state = state;
        this.stateQueue.pop()
    }

    manualNextUIState() {
        this.gameContainer.dataset.state = this.stateQueue.shift();
    }
}

class GameSocket {
    score

    constructor(gameId, ui) {
        this.gameId = gameId
        this.playerName = "alice"
        this.playerId = "?"
        this.players = []
        this.currentScaleId = 0

        this.ui = ui

        // Event Handlers
        this.handlers = new Map();
        this.on("AllowJoin", (data) => {
            this.playerId = data.playerId

            this.ui.setUIState("ready")
            this.ui.gameIdDisplay.textContent = this.gameId;
        });
        this.on("PlayerJoined", (data) => {
            this.ui.updatePlayerList(data.players.map(player => ({ name: player.second, id: player.first })));
        });
        this.on("ServerReady", (data) => {
            this.ui.setUIState("waiting")
        });
        this.on("RequestHint", (data) => {
            this.currentScaleId = data.scaleId;
            this.ui.hintHighDescription.textContent = data.category.highDescription;
            this.ui.hintLowDescription.textContent = data.category.lowDescription;
            this.ui.hintTarget.value = data.target;

            this.ui.setUIState("hint")
        });
        this.on("StartGame", (data) => {
            // TODO?
        });
        this.on("RequestGuess", (data) => {
            // New Scale by other player
            this.currentScaleId = data.scaleId;
            this.ui.guessHighDescription.textContent = data.category.highDescription;
            this.ui.guessLowDescription.textContent = data.category.lowDescription;
            this.ui.guessHint.textContent = data.hint;
            this.ui.guessInput.disabled = false;
            this.ui.submitGuessButton.disabled = false;

            this.ui.setUIState("guess")
        });
        this.on("RequestYourGuess", (data) => {
            // New Scale by this player

            this.currentScaleId = data.scaleId;
            this.ui.guessHighDescription.textContent = data.category.highDescription;
            this.ui.guessLowDescription.textContent = data.category.lowDescription;
            this.ui.guessHint.textContent = data.hint;
            this.ui.guessInput.disabled = true;
            this.ui.submitGuessButton.disabled = true;

            this.ui.setUIState("guess")
        });
        this.on("Score", (data) => {
            this.score = data.score;
            this.ui.scoreDisplay.textContent = data.score;
            this.ui.targetDisplay.textContent = data.target;

            if (data.guesses) {
                this.ui.scoreList.innerHTML = "";
                this.ui.scoreList.appendChild(document.createElement("li")).textContent = "Player name, Player guess, Score";

                data.guesses.forEach((guess) => {
                    const li = document.createElement("li");
                    li.textContent = `${guess.first}, ${guess.second}, ${guess.third}`;
                    this.ui.scoreList.appendChild(li);
                });
            }

            this.ui.setUIState("score")
        });
        this.on("EndGame", () => {
            this.ui.gameoverScoreDisplay.textContent = this.score;
            this.ui.setUIState("gameover")
        });
        this.on("Error", (data) => {
            console.error("Server error:", data.message);
        });

        // TODO this causes an error, but still works (fully qualified name is needed)
        this.ws = new WebSocket("game")
        this.ws.onmessage = (event) => {
            try {
                const data = JSON.parse(event.data);
                const eventType = data.type;

                if (this.handlers.has(eventType)) {
                    this.handlers.get(eventType)(data);
                } else {
                    console.error("Unhandled event type:", eventType, data);
                }
            } catch (err) {
                console.error("Failed to parse incoming WebSocket message:", err);
            }
        };

        this.ws.onopen = () => {
            this.requestJoin();
        }
        this.ws.onclose = (event) => {
            console.error(`Disconnected from server. Code: ${event.code}, Reason: "${event.reason}"`);
        };
        this.ws.onerror = (err) => console.error("WebSocket error:", err);
    }

    on(eventType, callback) {
        this.handlers.set(eventType, callback);
    }

    requestJoin() {
        this.playerName = this.ui.inputPlayerName.value.trim();
        this.sendEvent("RequestJoin", { gameId: this.gameId, name: this.playerName });
    }
    clientReady() {
        this.sendEvent("ClientReady");
    }
    submitHint(hint) {
        this.sendEvent("SubmitHint", { scaleId: this.currentScaleId, hint });
    }
    submitGuess(scaleId, guess) {
        this.sendEvent("SubmitGuess", { scaleId, guess });
    }

    sendEvent(type, payload = {}) {
        if (this.ws.readyState === WebSocket.OPEN) {
            this.ws.send(JSON.stringify({ type, ...payload }));
        }
    }
}

class Game {
    gameSocket;
    ui;

    constructor(ui) {
        this.ui = ui;

        this.ui.createGameButton.addEventListener("click", async () => {
            let gameId = "?";

            try {
                const response = await fetch("/createGame", { method: "POST" });
                this.ui.setUIState("waiting")
                gameId = await response.text();
            } catch (err) {
                console.error("Error creating game:", err);
            }

            this.gameSocket = new GameSocket(gameId, ui)
        });

        this.ui.joinGameButton.addEventListener("click", async () => {
            let gameId = ui.inputGameId.value.trim().toUpperCase();
            if (gameId && gameId.match(/^[A-Z]{4}$/)) {
                this.ui.setUIState("waiting");
                this.gameSocket = new GameSocket(gameId, this.ui);
            } else {
                console.error("Game ID is required to join a game.");
            }
        });

        this.ui.readyGameButton.addEventListener("click", async () => {
            this.ui.setUIState("waiting");
            this.gameSocket.clientReady();
        });

        this.ui.submitHintButton.addEventListener("click", async () => {
            const hint = this.gameSocket.ui.hintInput.value.trim();

            if (hint) {
                this.ui.setUIState("waiting");
                this.gameSocket.submitHint(hint);
                this.gameSocket.ui.hintInput.value = "";
            }
        });

        this.ui.submitGuessButton.addEventListener("click", async () => {
            const guess = this.gameSocket.ui.guessInput.value.trim();

            if (guess) {
                this.ui.setUIState("waiting");
                this.gameSocket.submitGuess(this.gameSocket.currentScaleId, guess);
                this.gameSocket.ui.guessInput.value = 50;
            }
        });

        this.ui.nextRoundButton.addEventListener("click", async () => {
            this.ui.manualNextUIState();
        });
    }
}

const gameUI = new GameUIElements()
const game = new Game(gameUI);
