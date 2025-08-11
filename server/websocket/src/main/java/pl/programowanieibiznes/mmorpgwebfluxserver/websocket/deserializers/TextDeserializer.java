package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.deserializers;

import org.springframework.core.io.buffer.DataBuffer;

import java.util.Optional;

public class TextDeserializer {

    public Optional<String> deserialize(DataBuffer dataBuffer) {
        int messageLength = dataBuffer.readableByteCount();
        if (messageLength > 0) {
            byte[] messageBytes = new byte[messageLength];
            dataBuffer.read(messageBytes);
            return Optional.of(new String(messageBytes));
        }

        return Optional.empty();
    }
}
