# Diagram sekwencji — Komunikacja Klient–Serwer (Iteracja 1)

```mermaid
sequenceDiagram
    actor White as Klient 1 (Białe)
    participant Server as CheckersServer / GameSession
    participant Engine as GameEngine
    participant Listener as NetworkBroadcastListener
    actor Black as Klient 2 (Czarne)

    White->>Server: TCP Connect
    Server-->>White: WELCOME WHITE
    Server-->>White: INFO Połączono jako Białe. Oczekiwanie na drugiego gracza...

    Note over White,Server: Próba ruchu przed dołączeniem przeciwnika
    White->>Server: MOVE A3-B4
    Server->>Engine: makeMove(WHITE, A3-B4)
    Note right of Engine: Stan WaitingForPlayersState odrzuca ruch
    Engine-->>Server: MoveResult.failure(GAME_NOT_STARTED)
    Server-->>White: ERROR GAME_NOT_STARTED ...

    Black->>Server: TCP Connect
    Server-->>Black: WELCOME BLACK
    Server->>Engine: startGame()
    Engine->>Listener: onGameStarted(board, WHITE)
    Listener-->>White: INFO / BOARD <64-chars> / TURN WHITE
    Listener-->>Black: INFO / BOARD <64-chars> / TURN WHITE

    Note over White,Black: Poprawny ruch zwykły (A3-B4)
    White->>Server: MOVE A3-B4
    Server->>Engine: makeMove(WHITE, A3-B4)
    Engine->>Engine: MoveValidationChain + ManMovementStrategy
    Engine->>Engine: Board.movePiece(A3, B4) + zmiana tury na BLACK
    Engine->>Listener: onMoveExecuted(WHITE, A3-B4, null, board, BLACK)
    Listener-->>White: MOVE_OK WHITE A3-B4 / BOARD / TURN BLACK
    Listener-->>Black: MOVE_OK WHITE A3-B4 / BOARD / TURN BLACK

    Note over White,Black: Błędny ruch poza turą
    White->>Server: MOVE C3-D4
    Server->>Engine: makeMove(WHITE, C3-D4)
    Engine-->>Server: MoveResult.failure(NOT_YOUR_TURN)
    Server-->>White: ERROR NOT_YOUR_TURN To nie Twoja tura...

    Note over White,Black: Pojedyncze bicie (np. B4-D6 nad C5)
    White->>Server: MOVE B4-D6
    Server->>Engine: makeMove(WHITE, B4-D6)
    Engine->>Engine: Board.movePiece(B4, D6) + Board.removePiece(C5)
    Engine->>Listener: onMoveExecuted(WHITE, B4-D6, C5, board, BLACK)
    Listener-->>White: MOVE_OK WHITE B4-D6 CAPTURED C5 / BOARD / TURN BLACK
    Listener-->>Black: MOVE_OK WHITE B4-D6 CAPTURED C5 / BOARD / TURN BLACK
```
