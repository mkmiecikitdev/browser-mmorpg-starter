package pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.abilities.Abilities;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@RequiredArgsConstructor
public enum MonsterPrefabricate {

    BROWN_SNAKE((byte) 0x01, MonsterBehaviorType.CLASSIC_AGGRESSIVE, "Brown snake", new Abilities(1, 1, 1, 1, 1, 10, 1, 1)),
    BROWN_CAT((byte) 0x02, MonsterBehaviorType.FRIENDLY, "Ozzy cat", new Abilities(0, 0, 0, 0, 0, 1, 0, 1));;

    private final byte typeId;
    private final MonsterBehaviorType monsterBehaviorType;
    private final String monsterName;
    private final Abilities abilities;

    private static final Map<Byte, MonsterPrefabricate> PREFABRICATES_MAP = Stream.of(values())
            .collect(Collectors.toMap(MonsterPrefabricate::getTypeId, it -> it));

    public static MonsterPrefabricate fromTypeId(byte typeId) {
        return PREFABRICATES_MAP.get(typeId);
    }

}
