package pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster;

import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;

import java.time.Duration;

public record MonsterSpawnData(byte monsterTypeId, Duration baseSpawnTime, Position position) {
}
