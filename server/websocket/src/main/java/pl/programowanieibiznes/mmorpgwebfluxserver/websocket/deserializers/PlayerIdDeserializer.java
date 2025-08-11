package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.deserializers;

import org.springframework.core.io.buffer.DataBuffer;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class PlayerIdDeserializer {

    public short deserialize(DataBuffer dataBuffer) {
        final var bb = ByteBuffer.allocate(2);
        bb.order(ByteOrder.BIG_ENDIAN);
        bb.put(dataBuffer.read());
        bb.put(dataBuffer.read());
        return bb.getShort(0);
    }
}
