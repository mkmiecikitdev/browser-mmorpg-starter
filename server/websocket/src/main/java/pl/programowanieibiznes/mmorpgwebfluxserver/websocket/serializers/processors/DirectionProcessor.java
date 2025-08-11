package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Direction;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.CommandSerializer;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

@RequiredArgsConstructor
public class DirectionProcessor implements CommandSerializer.Processor {

    private static final Map<Direction, Byte> STAND_DIR_TO_BYTE_MAP = Map.of(
            Direction.LEFT, (byte) 0x00,
            Direction.UP, (byte) 0x01,
            Direction.RIGHT, (byte) 0x02,
            Direction.DOWN, (byte) 0x03
    );

    private final Direction direction;

    @Override
    public void process(DataOutputStream dos) throws IOException {
        dos.writeByte(STAND_DIR_TO_BYTE_MAP.get(direction));
    }
}
