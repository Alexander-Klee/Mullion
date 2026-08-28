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
                id = "inputPlayerName"
                placeholder = "Enter your name..."
            }

            +"Click the button below to create a new game."
            button(classes = "btn btn-primary", type = ButtonType.button) {
                id = "createGameBtn"
                +"Create Game"
            }

            +"Click the button below to join a game."
            input(type = InputType.text) {
                id = "inputGameId"
                placeholder = "ID..."
            }
            button(classes = "btn btn-primary", type = ButtonType.button) {
                id = "joinGameBtn"
                +"Join"
            }
        }

        div(classes = "state-view") { // waiting screen to ready player
            attributes["data-for-state"] = "ready"

            +"Game ID: "
            p {
                id = "gameIdDisplay"
            }

            +"Waiting for other players..."
            br
            button(classes = "btn btn-primary", type = ButtonType.button) {
                id = "readyGameBtn"
                +"Ready"
            }

            +"Other players in the game:"
            ul {
                id = "playerList"
            }
        }

        div(classes = "state-view") { // submit hints
            attributes["data-for-state"] = "hint"
            // TODO change requests to submit

            +"Submit hints..."
            br
            p {
               id = "hintLowDescription"
            }
            p {
                id = "hintHighDescription"
            }
            p {
                id = "hintTarget"
            }
            input {
                id = "hintInput"
                type = InputType.text
                placeholder = "Enter your hint..."
            }
            button {
                id = "submitHintBtn"
                +"Submit Hint"
            }
        }

        div(classes = "state-view") { // submit guesses
            attributes["data-for-state"] = "guess"

            +"Submit guesses"
            br
            p {
                id = "guessLowDescription"
            }
            p {
                id = "guessHighDescription"
            }
            p {
                id = "guessHint"
            }
            input {
                id = "guessInput"
                type = InputType.number
                placeholder = "Enter your guess..."
            }
            button {
                id = "submitGuessBtn"
                +"Submit Guess"
            }
        }

        div(classes = "state-view") { // show score
            attributes["data-for-state"] = "waiting"

            +"Waiting for other players..."
        }

        div(classes = "state-view") { // show score
            attributes["data-for-state"] = "score"

            +"New Score: "
            br
            p {
                id = "scoreDisplay"
            }
        }

        div(classes = "state-view") { // game over
            attributes["data-for-state"] = "gameover"

            +"Game Over, Score: "
            br
            p {
                id = "gameoverScoreDisplay"
            }
        }

    }
}