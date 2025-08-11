package pl.programowanieibiznes.mmorpgwebfluxserver.logic.common;

import lombok.Getter;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;

@Getter
public abstract class IdentifiableObject {

    private final short id;
    private final byte typeId;
    private Position position;

    public IdentifiableObject(short id, byte typeId, Position position) {
        this.id = id;
        this.typeId = typeId;
        this.position = position;
    }

    public void updatePosition(Position newPos) {
        this.position = newPos;
    }
}
