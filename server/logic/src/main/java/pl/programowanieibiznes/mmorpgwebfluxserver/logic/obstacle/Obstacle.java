package pl.programowanieibiznes.mmorpgwebfluxserver.logic.obstacle;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RequiredArgsConstructor
@Getter
public enum Obstacle {

    TREE_1((byte) 0x00, "Big tree 1"),
    TREE_2((byte) 0x01, "Big tree 2"),
    TREE_3((byte) 0x02, "Big tree 3"),
    TREE_4((byte) 0x03, "Big tree 4"),
    TREE_5_BIG((byte) 0x04, "Big tree 5"),
    TREE_6_BIG((byte) 0x05, "Big tree 6"),

    PALM_1_BIG((byte) 0x06, "Big palm 1"),
    PALM_2_BIG((byte) 0x07, "Big palm 2"),
    PALM_3_BIG((byte) 0x08, "Big palm 3"),
    PALM_4_BIG((byte) 0x09, "Big palm 4"),

    STONE_1((byte) 0x10, "Stone 1"),
    STONE_2((byte) 0x11, "Stone 2"),
    STONE_3((byte) 0x12, "Stone 3"),
    STONE_4((byte) 0x13, "Stone 4"),
    STONE_5((byte) 0x14, "Stone 5"),
    STONE_6((byte) 0x15, "Stone 6"),
    STONE_7_BIG_BL((byte) 0x16, "Big stone 7"),
    STONE_7_BIG_BR((byte) 0x17, "Big stone 7"),
    STONE_7_BIG_TL((byte) 0x18, "Big stone 7"),
    STONE_7_BIG_TR((byte) 0x19, "Big stone 7")

    ;

    private final byte typeId;
    private final String obstacleName;

    private static final Map<Byte, Obstacle> OBSTACLES_MAP = Stream.of(values())
            .collect(Collectors.toMap(Obstacle::getTypeId, it -> it));

    public static Obstacle fromTypeId(byte typeId) {
        return OBSTACLES_MAP.get(typeId);
    }

    public byte toVisibleObject() {
        return this.typeId;
    }
}
