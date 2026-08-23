package de.amklee

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun main() {
    embeddedServer(CIO, port = 8080) {
        routing {
            get("/") {
                call.respondText("Hello, world!")
            }
        }
    }.start(wait = true)
}

//
//inline fun HTML.HtmlTemplate1(title: String, body: FlowContent.() -> Unit) {
//    head {
//
//    }
//    body {
//        p {
//            + "Hello, $title!"
//        }
//    }
//}