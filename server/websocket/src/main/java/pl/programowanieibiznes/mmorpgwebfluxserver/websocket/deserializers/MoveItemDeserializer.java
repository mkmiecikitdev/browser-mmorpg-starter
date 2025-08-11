package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.deserializers;

import org.springframework.core.io.buffer.DataBuffer;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PositionView;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.deserializers.models.MoveItemInputData;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;


public class MoveItemDeserializer {
    public MoveItemInputData deserialize(DataBuffer dataBuffer) {
        final var startPosX = ByteBuffer.allocate(2);
        startPosX.order(ByteOrder.BIG_ENDIAN);
        startPosX.put(dataBuffer.read());
        startPosX.put(dataBuffer.read());

        final var startPosY = ByteBuffer.allocate(2);
        startPosY.order(ByteOrder.BIG_ENDIAN);
        startPosY.put(dataBuffer.read());
        startPosY.put(dataBuffer.read());

        final var endPosX = ByteBuffer.allocate(2);
        endPosX.order(ByteOrder.BIG_ENDIAN);
        endPosX.put(dataBuffer.read());
        endPosX.put(dataBuffer.read());

        final var endPosY = ByteBuffer.allocate(2);
        endPosY.order(ByteOrder.BIG_ENDIAN);
        endPosY.put(dataBuffer.read());
        endPosY.put(dataBuffer.read());
        return new MoveItemInputData(
                new PositionView(startPosX.getShort(0), startPosY.getShort(0)),
                new PositionView(endPosX.getShort(0), endPosY.getShort(0)));
    }
}
