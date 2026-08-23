package de.amklee.components

import kotlinx.html.*

inline fun HTML.HtmlTemplate(title: String, crossinline body: FlowContent.() -> Unit) {
    head {
        meta(charset = "utf-8")
        title(title)
    }
    body {
        main {
            id = "main"
            div(classes = "content") {
                body()
            }
        }
    }
}