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

            +"Submit hints from 0 (top) to 100 (bottom)..."
            div {
                span(classes = "label-left") {
                    attributes["data-for"] = "submitSlider"
                    attributes["data-ref"] = "hintLowDescription"
                    +"Default text"
                }
                input(type = InputType.range) {
                    id = "submitSlider"
                    attributes["data-ref"] = "hintTarget"
                    min = "0"
                    max = "100"
                    value = "50"
                    disabled = true
//                    list = "quarterSteps" TODO: add steps (but w/o snapping?
                }
                span(classes = "label-right") {
                    attributes["data-for"] = "submitSlider"
                    attributes["data-ref"] = "hintHighDescription"
                    +"Default text"
                }
//                dataList {
//                    id = "quarterSteps"
//                    option {
//                        value = "0"
//                        label = "0"
//                    }
//                    option {
//                        value = "25"
//                        label = "25"
//                    }
//                    option {
//                        value = "50"
//                        label = "50"
//                    }
//                    option {
//                        value = "75"
//                        label = "75"
//                    }
//                    option {
//                        value = "100"
//                        label = "100"
//                    }
//                }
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
                attributes["data-ref"] = "guessHint"
            }
            div(classes = "range-wrapper") {
                span(classes = "label-left") {
                    attributes["data-for"] = "submitSlider"
                    attributes["data-ref"] = "guessLowDescription"
                    +"Default text"
                }
                input(type = InputType.range) {
                    id = "submitSlider"
                    attributes["data-ref"] = "guessInput"
                    min = "0"
                    max = "100"
                    value = "50"
//                    list = "quarterSteps"
                }
                span(classes = "label-right") {
                    attributes["data-for"] = "submitSlider"
                    attributes["data-ref"] = "guessHighDescription"
                    +"Default text"
                }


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

            ul {
                attributes["data-ref"] = "scoreList"
            }

            button {
                attributes["data-ref"] = "nextRoundButton"
                +"Next Round"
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