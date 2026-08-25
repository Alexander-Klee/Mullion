package de.amklee.pages

import kotlinx.html.FlowContent
import kotlinx.html.HtmlTagMarker
import kotlinx.html.p

@HtmlTagMarker
fun FlowContent.GamePage() {
    p {
        +"Welcome to Mullion Game!"
    }
}