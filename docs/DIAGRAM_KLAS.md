# Diagram klas — Warcaby (Iteracja 1)

```mermaid
classDiagram
    direction TB

    %% === MODEL DZIEDZINOWY ===
    class PieceColor {
        <<enumeration>>
        WHITE
        BLACK
        +forwardDirection() int
        +opposite() PieceColor
        +getDisplayName() String
    }

    class PieceType {
        <<enumeration>>
        MAN
    }

    class Position {
        -int row
        -int col
        +getRow() int
        +getCol() int
        +isValid() boolean
        +isDarkSquare() boolean
        +toNotation() String
    }

    class Move {
        -Position from
        -Position to
        +getFrom() Position
        +getTo() Position
        +toNotation() String
    }

    class Piece {
        -PieceColor color
        -PieceType type
        +man(color) Piece
        +getColor() PieceColor
        +getType() PieceType
    }

    class Field {
        -Position position
        -boolean dark
        -Piece piece
        +getPosition() Position
        +isDark() boolean
        +isEmpty() boolean
        +getPiece() Optional~Piece~
        +setPiece(piece) void
        +removePiece() Optional~Piece~
    }

    class Board {
        -Field[][] fields
        +isWithinBounds(pos) boolean
        +getField(pos) Field
        +getPiece(pos) Optional~Piece~
        +setPiece(pos, piece) void
        +removePiece(pos) Optional~Piece~
        +movePiece(from, to) void
        +countPieces(color) int
    }

    class BoardFactory {
        <<interface>>
        +createInitialBoard() Board
    }

    class StandardBoardFactory {
        +createInitialBoard() Board
    }

    Board "1" *-- "64" Field : zawiera
    Field "1" o-- "0..1" Piece : przechowuje
    Field --> Position
    Piece --> PieceColor
    Piece --> PieceType
    Move --> Position
    BoardFactory <|.. StandardBoardFactory
    StandardBoardFactory ..> Board : tworzy

    %% === SILNIK GRY (ENGINE) ===
    class GameEngine {
        -Board board
        -MoveValidationHandler validationChain
        -List~GameEventListener~ listeners
        -GameState state
        -PieceColor currentTurn
        +addListener(listener) void
        +startGame() void
        +makeMove(player, move) MoveResult
        +executeValidatedMove(player, move) MoveResult
        +transitionTo(newState) void
        +getBoard() Board
        +getCurrentTurn() PieceColor
        +getState() GameState
    }

    class GameState {
        <<interface>>
        +getName() String
        +startGame(engine) void
        +handleMove(engine, player, move) MoveResult
    }

    class WaitingForPlayersState
    class InProgressState

    class MoveValidationHandler {
        <<abstract>>
        -MoveValidationHandler next
        +setNext(nextHandler) MoveValidationHandler
        +validate(context) MoveResult
        #check(context) MoveResult
    }

    class TurnValidationHandler
    class BoundsAndColorValidationHandler
    class PieceOwnershipValidationHandler
    class DestinationEmptyValidationHandler
    class MovementRuleValidationHandler

    class PieceMovementStrategy {
        <<interface>>
        +validateMove(board, piece, move) MoveResult
    }

    class ManMovementStrategy
    class MovementStrategyRegistry {
        -Map~PieceType, PieceMovementStrategy~ strategies
        +register(type, strategy) void
        +getStrategy(type) PieceMovementStrategy
    }

    class GameEventListener {
        <<interface>>
        +onGameStarted(board, currentTurn) void
        +onMoveExecuted(player, move, capturedPos, board, nextTurn) void
    }

    GameEngine --> Board
    GameEngine --> GameState
    GameEngine --> MoveValidationHandler
    GameEngine o-- GameEventListener
    GameState <|.. WaitingForPlayersState
    GameState <|.. InProgressState
    MoveValidationHandler --> MoveValidationHandler : next
    MoveValidationHandler <|-- TurnValidationHandler
    MoveValidationHandler <|-- BoundsAndColorValidationHandler
    MoveValidationHandler <|-- PieceOwnershipValidationHandler
    MoveValidationHandler <|-- DestinationEmptyValidationHandler
    MoveValidationHandler <|-- MovementRuleValidationHandler
    MovementRuleValidationHandler --> MovementStrategyRegistry
    MovementStrategyRegistry o-- PieceMovementStrategy
    PieceMovementStrategy <|.. ManMovementStrategy

    %% === PROTOKÓŁ, SERWER I KLIENT ===
    class ProtocolCodec {
        +encode(message) String
        +decode(line) ProtocolMessage
    }

    class MoveNotationParser {
        +parsePosition(token) Position
        +parseMove(notation) Move
    }

    class BoardSerializer {
        +serialize(board) String
        +toGrid(serialized) char[][]
    }

    class CheckersServer {
        -int requestedPort
        -ExecutorService executorService
        +bind() void
        +start() void
        +stop() void
    }

    class GameSession {
        -GameEngine engine
        -ClientHandler whitePlayer
        -ClientHandler blackPlayer
        +attachFirstPlayer(handler) void
        +attachSecondPlayerAndStart(handler) boolean
        +handleMove(player, move) void
        +handleDisconnect(color) void
        +broadcast(message) void
    }

    class ClientHandler {
        -Socket socket
        -PieceColor color
        +run() void
        +sendMessage(message) void
        +close() void
    }

    class NetworkBroadcastListener

    class NetworkClient {
        -Socket socket
        -GameView view
        +connect(host, port) void
        +sendMove(moveNotation) void
        +sendQuit() void
        +close() void
    }

    class GameView {
        <<interface>>
        +onWelcome(assignedColor) void
        +onInfo(message) void
        +onBoardUpdated(serializedBoard) void
        +onTurnChanged(currentTurn) void
        +onMoveConfirmed(player, move, captured) void
        +onError(code, message) void
        +onOpponentLeft() void
        +onDisconnected(reason) void
    }

    class ConsoleGameView
    class ConsoleBoardRenderer

    CheckersServer --> GameSession
    GameSession --> GameEngine
    GameSession "1" *-- "0..2" ClientHandler
    GameEventListener <|.. NetworkBroadcastListener
    NetworkBroadcastListener --> GameSession
    NetworkBroadcastListener ..> BoardSerializer
    ClientHandler ..> ProtocolCodec
    ClientHandler ..> MoveNotationParser
    NetworkClient ..> ProtocolCodec
    NetworkClient --> GameView
    GameView <|.. ConsoleGameView
    ConsoleGameView --> ConsoleBoardRenderer
    ConsoleBoardRenderer ..> BoardSerializer
```
