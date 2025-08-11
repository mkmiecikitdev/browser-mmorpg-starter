package pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.tiles;

import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum Tile {
    GRASS((byte) 0x00, BigDecimal.ONE),
    WATER((byte) 0x01, BigDecimal.ZERO),
    PAVEMENT((byte) 0x02, BigDecimal.valueOf(0.75)),
    BLACK_PLATE((byte) 0x03, BigDecimal.valueOf(0.65)),
    SAND((byte) 0x04, BigDecimal.valueOf(2));

    private final byte typeId;
    private final BigDecimal slowdownFactor;

    private static final Map<Byte, Tile> TILE_MAP = Stream.of(values())
            .collect(Collectors.toMap(Tile::getTypeId, tile -> tile));

    Tile(byte typeId, BigDecimal slowdownFactor) {
        this.typeId = typeId;
        this.slowdownFactor = slowdownFactor;
    }

    public static Tile fromTypeId(byte typeId) {
        return TILE_MAP.get(typeId);
    }

    public byte getTypeId() {
        return typeId;
    }

    public BigDecimal getSlowdownFactor() {
        return slowdownFactor;
    }

    public byte toVisibleObject() {
        return this.typeId;
    }
}
