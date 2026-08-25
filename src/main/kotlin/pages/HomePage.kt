package de.amklee.sites

import kotlinx.html.FlowContent
import kotlinx.html.HtmlTagMarker
import kotlinx.html.a
import kotlinx.html.p

@HtmlTagMarker
fun FlowContent.HomePage() {
    p {
        +"Welcome to Mullion!"
    }
    a(href = "/game") {
        +"Go to Game"
    }
}