# Diagram maszyny stanów — Cykl życia rozgrywki (Iteracja 1)

```mermaid
stateDiagram-v2
    [*] --> WaitingForPlayers : utworzenie GameSession (dołącza Gracz 1 - WHITE)

    WaitingForPlayers --> WaitingForPlayers : MOVE [ERROR GAME_NOT_STARTED]
    WaitingForPlayers --> InProgress : dołączenie Gracza 2 (BLACK) / startGame()
    WaitingForPlayers --> Aborted : QUIT lub rozłączenie Gracza 1

    state InProgress {
        [*] --> WhiteTurn
        WhiteTurn --> BlackTurn : poprawny ruch lub pojedyncze bicie Białych
        BlackTurn --> WhiteTurn : poprawny ruch lub pojedyncze bicie Czarnych
        WhiteTurn --> WhiteTurn : błędny ruch [ERROR]
        BlackTurn --> BlackTurn : błędny ruch [ERROR]
    }

    InProgress --> Aborted : QUIT lub utrata połączenia gracza [OPPONENT_LEFT]
    Aborted --> [*]

    note right of InProgress
        Rozszerzalność na Iterację 2:
        - dodanie stanu MultiCaptureState (bicie wielokrotne)
        - dodanie stanu FinishedState (wygrana, poddanie, remis)
    end note
```
