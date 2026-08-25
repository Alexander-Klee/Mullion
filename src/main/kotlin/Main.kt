package de.amklee

import de.amklee.components.HtmlTemplate
import de.amklee.util.respondHtml
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.server.application.install
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.WebSockets
import io.ktor.server.websocket.receiveDeserialized
import io.ktor.server.websocket.sendSerialized
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.CloseReason
import io.ktor.websocket.close
import kotlinx.html.a
import kotlinx.html.p
import kotlinx.serialization.json.Json

fun Route.gameRoutes() {
    webSocket("/game") {
        val playerId = call.request.queryParameters["playerId"]
            ?: return@webSocket close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "Missing Player ID"))

        for (frame in incoming) {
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
    }
    get("/game") {
        call.respondHtml {
            HtmlTemplate("Mullion") {
                p {
                    +"Welcome to Mullion Game!"
                }
            }
        }
    }
}

fun Route.miscRoutes() {
    get("/") {
        call.respondHtml {
            HtmlTemplate("Mullion") {
                p {
                    +"Welcome to Mullion!"
                }
                a(href = "/game") {
                    +"Go to Game"
                }
            }
        }
    }
}

fun main() {
    embeddedServer(CIO, port = 8080) {
        routing {
            install(WebSockets) {
                contentConverter = KotlinxWebsocketSerializationConverter(Json)
            }
            miscRoutes()
            gameRoutes()
        }
    }.start(wait = true)
}