
class GameUIElements {
    minScreenTimeMs = 2000;
    currentStateStartTime = 0;
    isTransitioning = false;
    stateQueue = [];

    constructor() {
        this.gameContainer = document.getElementById("gameContainer");
        if (!this.gameContainer) {
            console.error("The game container is missing.");
        }

        // create screen
        this.inputGameId = document.getElementById("inputGameId")
        this.inputPlayerName = document.getElementById("inputPlayerName")
        if (!this.inputGameId || !this.inputPlayerName) {
            console.error("One or more required UI elements required for the create screen are missing")
        }

        // ready screen
        this.gameIdDisplay = document.getElementById("gameIdDisplay")
        this.playerList = document.getElementById("playerList")
        if (!this.gameIdDisplay || !this.playerList) {
            console.error("One or more required UI elements required for the ready screen are missing")
        }

        // hint submit screen
        this.hintLowDescription = document.getElementById("hintLowDescription");
        this.hintHighDescription = document.getElementById("hintHighDescription");
        this.hintTarget = document.getElementById("hintTarget");
        this.hintInput = document.getElementById("hintInput");
        if (!this.hintLowDescription || !this.hintHighDescription || !this.hintTarget || !this.hintInput) {
            console.error("One or more required UI elements for hint submit screen are missing.");
        }

        // guess submit screen
        this.guessLowDescription = document.getElementById("guessLowDescription");
        this.guessHighDescription = document.getElementById("guessHighDescription");
        this.guessHint = document.getElementById("guessHint");
        this.guessInput = document.getElementById("guessInput");
        if (!this.guessLowDescription || !this.guessHighDescription || !this.guessHint || !this.guessInput) {
            console.error("One or more required UI elements for guess submit screen are missing.");
        }

        // Score screen
        this.scoreDisplay = document.getElementById("scoreDisplay");
        if (!this.scoreDisplay) {
            console.error("The score display element is missing.");
        }

        // Gameover screen
        this.gameoverScoreDisplay = document.getElementById("gameoverScoreDisplay");
        if (!this.gameoverScoreDisplay) {
            console.error("The gameover score display element is missing.");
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

    setUIstate(state) {
        this.stateQueue.push(state);
        this.updateUIstate()
    }

    updateUIstate() {
        if (this.isTransitioning || this.stateQueue.length === 0) {
            return;
        }

        const currentState = this.gameContainer.dataset.state;

        if (this.stateQueue[0] === currentState) {
            this.stateQueue.shift();
            this.updateUIstate();
            return;
        }

        const statesWithMinDisplayTime = ["hint", "guess", "score"];
        const elapsed = Date.now() - this.currentStateStartTime;

        // Delay transition ONLY if the CURRENT state requires minimum time and hasn't met it yet
        if (statesWithMinDisplayTime.includes(currentState) && elapsed < this.minScreenTimeMs) {
            this.isTransitioning = true;
            setTimeout(() => {
                this.isTransitioning = false;
                this.updateUIstate();
            }, this.minScreenTimeMs - elapsed);
            return;
        }

        this.gameContainer.dataset.state = this.stateQueue.shift();
        this.currentStateStartTime = Date.now();

        this.updateUIstate();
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

            this.ui.setUIstate("ready")
            this.ui.gameIdDisplay.textContent = this.gameId;
        });
        this.on("PlayerJoined", (data) => {
            this.ui.updatePlayerList(data.players.map(player => ({ name: player.second, id: player.first })));
        });
        this.on("ServerReady", (data) => {
            this.ui.setUIstate("waiting")
        });
        this.on("RequestHint", (data) => {
            // console.log(`Give a hint for scale ${data.scaleId}, categoryLow: ${data.category.lowDescription}, categoryHigh: ${data.category.highDescription}, target ${data.target}`);

            this.currentScaleId = data.scaleId;
            this.ui.hintHighDescription.textContent = data.category.highDescription;
            this.ui.hintLowDescription.textContent = data.category.lowDescription;
            this.ui.hintTarget.textContent = data.target;

            this.ui.setUIstate("hint")
        });
        this.on("StartGame", (data) => {
            // TODO?
        });
        this.on("RequestGuess", (data) => {
            // TODO ignore own scale
            // console.log(`Given a hint for scale ${data.scaleId}, categoryLow: ${data.category.lowDescription}, categoryHigh: ${data.category.highDescription}, hint: ${data.hint}`);

            this.currentScaleId = data.scaleId;
            this.ui.guessHighDescription.textContent = data.category.highDescription;
            this.ui.guessLowDescription.textContent = data.category.lowDescription;
            this.ui.guessHint.textContent = data.hint;

            this.ui.setUIstate("guess")
        });
        this.on("Score", (data) => {
            this.score = data.score;
            this.ui.scoreDisplay.textContent = data.score;
            this.ui.setUIstate("score")
        });
        this.on("EndGame", () => {
            this.ui.gameoverScoreDisplay.textContent = this.score;
            this.ui.setUIstate("gameover")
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

        document.getElementById("createGameBtn").addEventListener("click", async () => {
            let gameId = "?";

            try {
                const response = await fetch("/createGame", { method: "POST" });
                this.ui.setUIstate("waiting")
                gameId = await response.text();

                // TODO: Display the gameId to the user in the UI
                console.log("Game created:", gameId);
            } catch (err) {
                console.error("Error creating game:", err);
            }

            this.gameSocket = new GameSocket(gameId, ui)
        });

        document.getElementById("joinGameBtn").addEventListener("click", async () => {
            let gameId = ui.inputGameId.value.trim();
            if (gameId) {
                this.ui.setUIstate("waiting")
                this.gameSocket = new GameSocket(gameId, this.ui)
            } else {
                console.error("Game ID is required to join a game.");
            }
        });

        document.getElementById("readyGameBtn").addEventListener("click", async () => {
            this.ui.setUIstate("waiting")
            this.gameSocket.clientReady()
        });

        document.getElementById("submitHintBtn").addEventListener("click", async () => {
            const hint = this.gameSocket.ui.hintInput.value.trim();

            if (hint) {
                this.ui.setUIstate("waiting")
                this.gameSocket.submitHint(hint);
                this.gameSocket.ui.hintInput.value = "";
            }
        });

        document.getElementById("submitGuessBtn").addEventListener("click", async () => {
            const guess = this.gameSocket.ui.guessInput.value.trim();

            if (guess) {
                this.ui.setUIstate("waiting")
                this.gameSocket.submitGuess(this.gameSocket.currentScaleId, guess);
                this.gameSocket.ui.guessInput.value = "";
            }
        });
    }
}

const gameUI = new GameUIElements()
const game = new Game(gameUI);
