package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.deserializers;

import org.springframework.core.io.buffer.DataBuffer;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PositionView;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class DoActionDeserializer {
    public PositionView deserialize(DataBuffer dataBuffer) {
        final var x = ByteBuffer.allocate(2);
        x.order(ByteOrder.BIG_ENDIAN);
        x.put(dataBuffer.read());
        x.put(dataBuffer.read());

        final var y = ByteBuffer.allocate(2);
        y.order(ByteOrder.BIG_ENDIAN);
        y.put(dataBuffer.read());
        y.put(dataBuffer.read());
        return new PositionView(x.getShort(0), y.getShort(0));
    }
}
