package de.amklee

import io.ktor.server.websocket.WebSocketServerSession
import io.ktor.server.websocket.sendSerialized
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random

@Serializable
sealed interface ClientEvent {
    @Serializable
    @SerialName("RequestJoin")
    data class RequestJoin(val gameId: String, val name: String) : ClientEvent

    @Serializable
    @SerialName("ClientReady")
    object ClientReady : ClientEvent

    @Serializable
    @SerialName("SubmitHint")
    data class SubmitHint(val scaleId: Int, val hint: String) : ClientEvent

    @Serializable
    @SerialName("SubmitGuess")
    data class SubmitGuess(val scaleId: Int, val guess: Int) : ClientEvent
}

@Serializable
sealed interface ServerEvent {
    @Serializable
    @SerialName("PlayerJoined")
    data class PlayerJoined(val players: List<Pair<String, String>>) : ServerEvent
    @Serializable
    @SerialName("AllowJoin")
    data class AllowJoin(val playerId: String) : ServerEvent

    @Serializable
    @SerialName("ServerReady")
    object ServerReady : ServerEvent
    @Serializable
    @SerialName("StartGame")
    data object StartGame : ServerEvent

    @Serializable
    @SerialName("EndGame")
    data object EndGame : ServerEvent

    @Serializable
    @SerialName("RequestHint")
    data class RequestHint(val scaleId: Int, val category: Category, val target: Int) : ServerEvent

    @Serializable
    @SerialName("RequestGuess")
    data class RequestGuess(val scaleId: Int, val category: Category, val hint: String) : ServerEvent
    @Serializable
    @SerialName("RequestYourGuess")
    data class RequestYourGuess(val scaleId: Int, val category: Category, val hint: String) : ServerEvent

    @Serializable
    @SerialName("Score")
    data class Score(val score: Int, val target: Int, val guesses: List<Triple<String, Int, Int>>) : ServerEvent

    @Serializable
    @SerialName("Error")
    data class Error(val message: String) : ServerEvent
}

@Serializable
class Category(val lowDescription: String, val highDescription: String) {
    companion object {
        val categories = listOf(
//            Category("Soft", "Hard"),
//            Category("Low Risk", "High Risk"),
//            Category("Low Cost", "High Cost"),
//            Category("Banane", "Apfel"),
//            Category("Annoying", "Entertaining"),
            Category("Juliane", "Alex"),
//            Category("Riecht Übel...", "Riecht gut!"),
            Category("Introvertiert", "Extrovertiert"),
            Category("Essbar", "Nicht Essbar"),
            Category("Weißheit", "Wand-Tatoo Spruch"),
            Category("Green Flag", "Red Flag"),
//            Category("Würde ich meiner Mutter erzählen.", "Nehme ich ins Grab mit."),
//            Category("Gründ für kleinen Streit in der Bezeiehung.", "Grund für Kriegserklärung."),
            Category("Schlechtes Tattoo Motiv", "Gutes Tattoo Motiv"),
//            Category("Legitime Entschuldigung für zu Spät kommen.", "Eklatante Lüge"),
            Category("Antike Zauberformel.", "Ikea Möbelstück"),
            Category("Aberglaube", "Wahrheit"),
            Category("Guter Ort fürs erste Date.", "Direktes Todesurteil."),
            Category("Könnte eine Sekte sein.", "Völlig normaler Hobby Verein."),
            Category("Guter Name für Kind", "Legitimer Mobbing Grund"),
            Category("Held mit bösen absichten.", "Tatsächlich netter Bösewicht"),
            Category("Nettes Gesellschaftsspiel", "Ihr könnt ruhig ohne mich Spielen."),
            Category("Gutes Geschenk", "Hast du das in der letzten Minute an der Tankstelle gekauft?"),
        )
    }
}

class Scale(val id: Int, val category: Category, val target: Int, var hint: String?, val player: Player){
    companion object {
        private val idSequence = AtomicInteger(1)

        /**
         * Generates a random Scale with a random category and target score.
         * Default range is set to 1..100 (inclusive).
         */
        fun generate(
            minTarget: Int = 1,
            maxTarget: Int = 100,
            player: Player
        ): Scale {
            val randomCategory = Category.categories.random()
            val randomTarget = Random.nextInt(minTarget, maxTarget + 1)

            return Scale(
                id = idSequence.getAndIncrement(),
                category = randomCategory,
                target = randomTarget,
                hint = null,
                player = player
            )
        }
    }
}

enum class PlayerState {
    NOT_READY,
    READY,
    SUBMITTED_ALL_HINTS,
}

class Player(val id: String, val name: String, var state: PlayerState = PlayerState.NOT_READY, val session: WebSocketServerSession) {
    var currentGuess: Int? = null

    var numScales = 0

    fun newScale(): Scale {
        val scale = Scale.generate(player = this)
        numScales++
        return scale
    }
}

enum class GameState {
    WAITING_FOR_PLAYERS,
    HINTS,
    GUESSES,
    COMPLETED
}

class Game(val id: String, val numPlayerScales: Int = 3) {
    val players = mutableListOf<Player>()
    var state = GameState.WAITING_FOR_PLAYERS
    var score = 0

    var scales: MutableList<Scale> = mutableListOf()
    var currentScale = 0

    fun evaluateScore(guess: Int, target: Int): Int {
        val difference = kotlin.math.abs(guess - target)
        return when {
            difference == 0 -> 10
            difference <= 5 -> 7
            difference <= 10 -> 5
            difference <= 20 -> 3
            else -> 0
        }
    }

    suspend fun broadcast(event: ServerEvent, except: Player? = null) {
        players.forEach { player ->
            if (player != except) {
                player.session.sendSerialized(event)
            }
        }
    }

    suspend fun sendNewScale() {
        // Broadcast the new scale to all players, except the one who submitted the hint
        val scale = scales[currentScale]
        broadcast(
            ServerEvent.RequestGuess(
                currentScale,
                scale.category,
                scale.hint ?: "Error: No hint provided"
            ),
            except = scale.player
        )
        scale.player.session.sendSerialized<ServerEvent>(
            ServerEvent.RequestYourGuess(
                currentScale,
                scale.category,
                scale.hint ?: "Error: No hint provided"
            )
        )
    }

    suspend fun addPlayer(playerId: String, name: String, session: WebSocketServerSession) {
        players.add(Player(playerId, name, session = session))
        broadcast(ServerEvent.PlayerJoined(players.map { Pair(it.id, it.name) }))
    }

    suspend fun handleEvent(playerId: String, event: ClientEvent, session: WebSocketServerSession): List<ServerEvent> {
        val player = players.find { it.id == playerId }
            ?: return listOf(ServerEvent.Error("Player not found in the game."))

        return when (event) {
            is ClientEvent.RequestJoin -> {
                // handled in the WebSocket route, so we can ignore it here
                emptyList()
            }

            ClientEvent.ClientReady -> {
                if (state != GameState.WAITING_FOR_PLAYERS)
                    return listOf(ServerEvent.Error("Game is not in a state to accept new players."))

                // Mark player as ready
                player.state = PlayerState.READY

                // Check if all players are ready
                if (players.all { it.state == PlayerState.READY }) {
                    state = GameState.HINTS
                    broadcast(ServerEvent.ServerReady)

                    // give every player a scale to submit hints for
                    for (p in players) {
                        val newScale = p.newScale()
                        scales.add(newScale)

                        p.session.sendSerialized<ServerEvent>(ServerEvent.RequestHint(
                            scales.lastIndex, newScale.category, newScale.target
                        ))
                    }
                }
                emptyList()
            }

            is ClientEvent.SubmitHint -> {
                if (state != GameState.HINTS)
                    return listOf(ServerEvent.Error("Game is not in a state to accept hints."))

                if (event.scaleId < 0 || event.scaleId >= scales.size)
                    return listOf(ServerEvent.Error("Invalid scale ID: ${event.scaleId}"))
                if (scales[event.scaleId].hint != null)
                    return listOf(ServerEvent.Error("Hint for scale ID ${event.scaleId} has already been submitted."))

                scales[event.scaleId].hint = event.hint

                // New Scale until limit reached
                if (player.numScales < numPlayerScales) {
                    val newScale = player.newScale()
                    scales.add(newScale)
                    return listOf(ServerEvent.RequestHint(scales.lastIndex, newScale.category, newScale.target))
                } else {
                    // All scales for this player have hints submitted
                    player.state = PlayerState.SUBMITTED_ALL_HINTS

                    if (players.all { it.state == PlayerState.SUBMITTED_ALL_HINTS }) {
                        state = GameState.GUESSES
                        broadcast(ServerEvent.StartGame)
                        currentScale = 0

                        sendNewScale()
                    }
                }

                emptyList()
            }

            is ClientEvent.SubmitGuess -> {
                if (state != GameState.GUESSES)
                    return listOf(ServerEvent.Error("Game is not in a state to accept guesses."))

                // Handle guess submission
                val scale = scales[currentScale]
                player.currentGuess = event.guess
                if (players.all { it.currentGuess != null || it == scale.player }) {
                    // All players (except the one who submitted the guess) have submitted guesses
                    val cleanGuesses = mutableListOf<Triple<String, Int, Int>>()
                    for (p in players) {
                        if (p == scale.player) continue

                        val es = evaluateScore(p.currentGuess!!, scale.target)
                        cleanGuesses += Triple(p.name, p.currentGuess!!, es)
                        score += es
                    }
                    broadcast(ServerEvent.Score(score, scale.target, cleanGuesses))

                    // clear current guesses for next round
                    players.forEach { it.currentGuess = null }

                    // TODO shuffle this, since it will reflect the order in which players submitted their guesses
                    currentScale++
                    // end game
                    if (currentScale >= scales.size) {
                        state = GameState.COMPLETED
                        broadcast(ServerEvent.EndGame)
                        GameRegistry.endGame(id)
                        return emptyList()
                    }

                    // new round
                    sendNewScale()
                }
                emptyList()
            }

        }
    }
}

// TODO delete games older than a certain threshold to prevent memory leaks
object GameRegistry {
    // Maps Player ID -> Game instance
    private val playerToGame = ConcurrentHashMap<String, Game>()

    // Maps Game ID -> Game instance (for quick game lookup)
    private val activeGames = ConcurrentHashMap<String, Game>()


    fun getGameById(gameId: String): Game? {
        return activeGames[gameId]
    }

    /**
     * Registers a player to a specific game.
     */
    fun assignPlayer(playerId: String, game: Game) {
        playerToGame[playerId] = game
        activeGames.putIfAbsent(game.id, game)
    }

    /**
     * Retrieves the game a player currently belongs to.
     */
    fun getGameForPlayer(playerId: String): Game? {
        return playerToGame[playerId]
    }

    /**
     * Removes a player when they disconnect or leave.
     */
    fun removePlayer(playerId: String) {
        playerToGame.remove(playerId)
    }

    /**
     * Cleans up an entire game and removes all associated player mappings.
     */
    fun endGame(gameId: String) {
        activeGames.remove(gameId)
        playerToGame.entries.removeIf { it.value.id == gameId }
    }

    fun createGame(): String {
        val game = Game(generateUniqueGameId(), numPlayerScales = 2)
        activeGames[game.id] = game

        return game.id
    }


    fun getActiveGamesCount(): Int = activeGames.size

    private fun generateUniqueGameId(): String {
        var id: String
        do {
            id = (1..4)
                .map { ('A'..'Z').random() }
                .joinToString("")
        } while (activeGames.containsKey(id))
        return id
    }

    fun generateUniquePlayerId(): String {
        var id: String
        do {
            id = (1..8)
                .map { ('A'..'Z').random() }
                .joinToString("")
        } while (playerToGame.containsKey(id))
        return id
    }
}