package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.deserializers;

import org.springframework.core.io.buffer.DataBuffer;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Vector;

public class VectorDeserializer {

    public Vector deserialize(DataBuffer dataBuffer) {
        return new Vector(dataBuffer.read(), dataBuffer.read(), (byte) 0);
    }
}
