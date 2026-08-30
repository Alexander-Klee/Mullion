package de.amklee.pages

import kotlinx.html.*

@HtmlTagMarker
fun FlowContent.GamePage() {
    link(rel = "stylesheet", href = "/static/game.css")
    script {
        src = "/static/game.js"
        type = "text/javascript"
        defer = true
    }
    p {
        +"Welcome to Mullion Game!"
    }
    div {
        id = "gameContainer"
        attributes["data-state"] = "create"

        div(classes = "state-view") { // Create/Join Game
            attributes["data-for-state"] = "create"

            +"Player Name: "
            input(type = InputType.text) {
                attributes["data-ref"] = "inputPlayerName"
                placeholder = "Enter your name..."
            }

            +"Click the button below to create a new game."
            button(classes = "btn btn-primary", type = ButtonType.button) {
                attributes["data-ref"] = "createGameButton"
                +"Create Game"
            }

            +"Click the button below to join a game."
            input(type = InputType.text) {
                attributes["data-ref"] = "inputGameId"
                placeholder = "ID..."
            }
            button(classes = "btn btn-primary", type = ButtonType.button) {
                attributes["data-ref"] = "joinGameButton"
                +"Join"
            }
        }

        div(classes = "state-view") { // waiting screen to ready player
            attributes["data-for-state"] = "ready"

            +"Game ID: "
            p {
                attributes["data-ref"] = "gameIdDisplay"
            }

            +"Waiting for other players..."
            button(classes = "btn btn-primary", type = ButtonType.button) {
                attributes["data-ref"] = "readyGameButton"
                +"Ready"
            }

            +"Other players in the game:"
            ul {
                attributes["data-ref"] = "playerList"
            }
        }

        div(classes = "state-view") { // submit hints
            attributes["data-for-state"] = "hint"
            // TODO rename requests to submit

            +"Submit hints..."
            br
            p {
                attributes["data-ref"] = "hintLowDescription"
            }
            p {
                attributes["data-ref"] = "hintHighDescription"
            }
            p {
                attributes["data-ref"] = "hintTarget"
            }
            input {
                attributes["data-ref"] = "hintInput"
                type = InputType.text
                placeholder = "Enter your hint..."
            }
            button {
                attributes["data-ref"] = "submitHintButton"
                +"Submit Hint"
            }
        }

        div(classes = "state-view") { // submit guesses
            attributes["data-for-state"] = "guess"

            +"Submit guesses"
            p {
                attributes["data-ref"] = "guessLowDescription"
            }
            p {
                attributes["data-ref"] = "guessHighDescription"
            }
            p {
                attributes["data-ref"] = "guessHint"
            }
            input {
                attributes["data-ref"] = "guessInput"
                type = InputType.number
                placeholder = "Enter your guess..."
            }
            button {
                attributes["data-ref"] = "submitGuessButton"
                +"Submit Guess"
            }
        }

        div(classes = "state-view") { // waiting
            attributes["data-for-state"] = "waiting"

            +"Waiting for other players..."
        }

        div(classes = "state-view") { // show score
            attributes["data-for-state"] = "score"

            +"New Score: "
            p {
                attributes["data-ref"] = "scoreDisplay"
            }
            +"The target was:"
            p {
                attributes["data-ref"] = "targetDisplay"
            }
        }

        div(classes = "state-view") { // game over
            attributes["data-for-state"] = "gameover"

            +"Game Over, Score: "
            p {
                attributes["data-ref"] = "gameoverScoreDisplay"
            }
        }

    }
}