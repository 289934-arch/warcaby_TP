package pl.edu.pwr.warcaby.protocol;

import java.util.Locale;

/**
 * Kodowanie i dekodowanie linii tekstu TCP na obiekty {@link ProtocolMessage}.
 */
public final class ProtocolCodec {

    private ProtocolCodec() {
    }

    public static String encode(ProtocolMessage message) {
        if (message == null) {
            throw new IllegalArgumentException("Wiadomość nie może być null");
        }
        if (message.getPayload().isEmpty()) {
            return message.getType().name();
        }
        return message.getType().name() + " " + message.getPayload();
    }

    public static ProtocolMessage decode(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Pusta linia komunikatu");
        }
        String trimmed = line.trim();
        int spaceIdx = trimmed.indexOf(' ');
        String commandPart = spaceIdx < 0 ? trimmed : trimmed.substring(0, spaceIdx);
        String payloadPart = spaceIdx < 0 ? "" : trimmed.substring(spaceIdx + 1).trim();

        try {
            MessageType type = MessageType.valueOf(commandPart.toUpperCase(Locale.ROOT));
            return new ProtocolMessage(type, payloadPart);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Nieznana komenda protokołu: " + commandPart, ex);
        }
    }
}
