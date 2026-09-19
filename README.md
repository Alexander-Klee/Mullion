# Mullion

A very simple turn based multiplayer game, where players submit hints to enable their teammates to guess a number.
Loosely inspired by Wavelengths.

## Server-Client communication

The server and client communicate using WebSockets. The server is responsible for managing the game state, while the clients handle user input and display the game interface.
There are three phases of communication between the server and clients: joining the game, submitting the hints, and submitting the guesses.

### Phase 1: Join
- find players (enter code, QR code?)
- enter name
```mermaid
sequenceDiagram
    participant Server
    participant JoiningPlayer
    participant Player*
    
    
	JoiningPlayer->>Server: RequestJoin(GameId, Name)
	Server->>JoiningPlayer: AllowJoin(PlayerId)
	Server-->>Player*: PlayerJoined(Players)
	
	
	JoiningPlayer->>Server: ClientReady(Name)
	note over Server, Player*: All Players Ready
	Server-->>Player*: ServerReady
```

### Phase 2: Hints
- given number 1-100 and scale, enter hint
```mermaid
sequenceDiagram
	Server->>Player1: ServerReady
    
    loop n
	    Server->>Player1: RequestHint(ScaleId, Category, Target)
	    Player1->>Server: SubmitHint(ScaleId, Hint)
	end
	
	note over Server,Player1: All Players submitted n Hints
	
	Server->>Player1: Start Game
```

### Phase 3: Guess
- given hint and scale, enter number
- add the distance of each player to score
```mermaid
sequenceDiagram
    participant Server
    participant Player1
    participant Player*
    
	Server->>Player1: Start Game
    
    loop n * Players
	    Server->>Player1: RequestGuess(ScaleId, Category, Hint)
	    Player1->>Server: SubmitGuess(ScaleId, Guess)
	    Note over Server,Player*: All Players made guess (except owning Player?)
	    Server-->>Player*: Score(Score, Target)
	end
	
	Server-->>Player*: End Game
	
```
## TODO

- [x] Disable guessing on hints oneself submitted
- [x] let players advance from the scoring display
- [x] Display all guesses on score screen after round
- [x] clean up join game code (eg. accept lower case, trim whitespace)
- [ ] Handle disconnects before ready properly
- [ ] Delete older games (or when all have disconnected)
- [ ] Dont give the same category twice
- [ ] Disable 1 player games
- [ ] Factor out categories to file
- [ ] create direct join endpoint
- [ ] add a way to restart the game
- [ ] nicer UI
- [ ] tests?
