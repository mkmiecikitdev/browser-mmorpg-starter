package pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate;

import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Field;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Stream;

public record MapPart(Map<Position, Field> asMap, Field[][] asMatrix, short rowStart, short colStart, short rows,
                      short cols) {

    public Stream<Field[]> asStream() {
        return Arrays.stream(asMatrix);
    }

    public boolean contains(Position pos) {
        return pos.x() >= colStart && pos.x() < colStart + cols &&
                pos.y() >= rowStart && pos.y() < rowStart + rows;
    }
}
