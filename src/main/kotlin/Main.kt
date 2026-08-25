package de.amklee

import de.amklee.components.HtmlTemplate
import de.amklee.pages.GamePage
import de.amklee.sites.HomePage
import de.amklee.util.respondHtml
import io.ktor.serialization.kotlinx.*
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.serialization.json.Json

fun Route.gameRoutes() {
    webSocket("/game") {
        val playerId = call.request.queryParameters["playerId"]
            ?: return@webSocket close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "Missing Player ID"))

        try {
            while (true) {
                val event = receiveDeserialized<ClientEvent>()

                GameRegistry.getGameForPlayer(playerId)?.let { game ->
                    val responses = game.handleEvent(playerId, event, this)
                    for (response in responses) {
                        sendSerialized(response)
                    }
                } ?: run {
                    if (event is ClientEvent.RequestJoin) {
                        val game = GameRegistry.getGameById(event.gameId)
                            ?: return@webSocket close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "GameId not found"))

                        if (game.state != GameState.WAITING_FOR_PLAYERS)
                            return@webSocket close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "Game is not accepting new players"))

                        GameRegistry.assignPlayer(playerId, game)
                        game.addPlayer(playerId, event.name, this)
                    } else
                    sendSerialized(ServerEvent.Error("No game found for player ID: $playerId"))
                }
            }
        } catch (e: ClosedReceiveChannelException) {
            println("Player $playerId disconnected")
        } catch (e: Exception) {
            println("Error in websocket session for $playerId: ${e.message}")
        } finally {
            // TODO Clean up session in GameRegistry
        }
    }
    get("/game") {
        call.respondHtml {
            HtmlTemplate("Mullion") {
                GamePage()
            }
        }
    }
}

fun Route.miscRoutes() {
    get("/") {
        call.respondHtml {
            HtmlTemplate("Mullion") {
                HomePage()
            }
        }
    }
}

fun main() {
    embeddedServer(CIO, port = 8080) {
        install(WebSockets) {
            contentConverter = KotlinxWebsocketSerializationConverter(Json)
        }

        routing {
            miscRoutes()
            gameRoutes()
        }
    }.start(wait = true)
}