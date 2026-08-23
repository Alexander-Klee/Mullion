package de.amklee

import de.amklee.components.HtmlTemplate
import de.amklee.util.respondHtml
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.routing.*
import kotlinx.html.p

fun Route.routing() {
    get("/") {
        call.respondHtml {
            HtmlTemplate("Mullion") {
                p {
                    +"Welcome to Mullion!"
                }
            }
        }
    }
}

fun main() {
    embeddedServer(CIO, port = 8080) {
        routing {
            routing()
        }
    }.start(wait = true)
}