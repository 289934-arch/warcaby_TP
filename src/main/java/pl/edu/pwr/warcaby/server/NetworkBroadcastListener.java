package pl.edu.pwr.warcaby.server;

import java.util.Objects;
import pl.edu.pwr.warcaby.engine.GameEventListener;
import pl.edu.pwr.warcaby.model.Board;
import pl.edu.pwr.warcaby.model.Move;
import pl.edu.pwr.warcaby.model.PieceColor;
import pl.edu.pwr.warcaby.model.Position;
import pl.edu.pwr.warcaby.protocol.BoardSerializer;
import pl.edu.pwr.warcaby.protocol.ProtocolMessage;

/**
 * Konkretny obserwator {@link GameEventListener} rozsyłający zmiany stanu gry do obu klientów w sesji.
 */
public class NetworkBroadcastListener implements GameEventListener {
    private final GameSession session;

    public NetworkBroadcastListener(GameSession session) {
        this.session = Objects.requireNonNull(session, "Sesja gry nie może być null");
    }

    @Override
    public void onGameStarted(Board board, PieceColor currentTurn) {
        session.broadcast(ProtocolMessage.info("Obaj gracze dołączyli. Gra rozpoczęta!"));
        session.broadcast(ProtocolMessage.board(BoardSerializer.serialize(board)));
        session.broadcast(ProtocolMessage.turn(currentTurn));
    }

    @Override
    public void onMoveExecuted(PieceColor player, Move move, Position capturedPosition,
                               Board board, PieceColor nextTurn) {
        session.broadcast(ProtocolMessage.moveOk(player, move, capturedPosition));
        session.broadcast(ProtocolMessage.board(BoardSerializer.serialize(board)));
        session.broadcast(ProtocolMessage.turn(nextTurn));
    }
}
