package pl.edu.pwr.warcaby.server;

import java.util.Objects;
import pl.edu.pwr.warcaby.engine.GameEventListener;
import pl.edu.pwr.warcaby.engine.GameOutcome;
import pl.edu.pwr.warcaby.engine.MoveResult;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.protocol.BoardSerializer;
import pl.edu.pwr.warcaby.protocol.ProtocolMessage;

/**
 * Konkretny obserwator {@link GameEventListener} rozsyłający zmiany stanu gry,
 * podświetlane legalne ruchy oraz wynik zakończenia partii do klientów w sesji.
 */
public class NetworkBroadcastListener implements GameEventListener {
    private final GameSession session;

    public NetworkBroadcastListener(GameSession session) {
        this.session = Objects.requireNonNull(session, "Sesja gry nie może być null");
    }

    @Override
    public void onGameStarted(Board board, PieceColor currentTurn) {
        session.broadcast(ProtocolMessage.info("Gra rozpoczęta! Rozpoczynają Białe."));
        session.broadcast(ProtocolMessage.board(BoardSerializer.serialize(board)));
        session.broadcast(ProtocolMessage.turn(currentTurn));
        session.broadcastLegalMoves();
    }

    @Override
    public void onMoveExecuted(PieceColor player, Move move, MoveResult result,
                               Board board, PieceColor nextTurn) {
        session.broadcast(ProtocolMessage.moveOk(player, move, result));
        session.broadcast(ProtocolMessage.board(BoardSerializer.serialize(board)));
        if (result.isMultiCaptureContinuation()) {
            session.broadcast(ProtocolMessage.info(
                    "Bicie wielokrotne! " + player.getDisplayName()
                            + " kontynuują bicie z pola " + move.getTo().toNotation() + "."));
        }
        if (result.isPromoted()) {
            session.broadcast(ProtocolMessage.info(
                    "Promocja na damkę! Figura " + player.getDisplayName()
                            + " na polu " + move.getTo().toNotation() + " awansowała."));
        }
        session.broadcast(ProtocolMessage.turn(nextTurn));
        session.broadcastLegalMoves();
    }

    @Override
    public void onGameEnded(GameOutcome outcome, Board board) {
        session.broadcast(ProtocolMessage.emptyLegalMoves());
        session.broadcast(ProtocolMessage.gameOver(outcome));
        session.broadcast(ProtocolMessage.info(outcome.formatSummary()));
    }
}
