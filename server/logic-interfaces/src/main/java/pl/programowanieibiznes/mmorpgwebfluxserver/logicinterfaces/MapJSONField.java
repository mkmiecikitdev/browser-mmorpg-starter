package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

public record MapJSONField(MapJSONPosition position, byte tileTypeId, Byte obstacleTypeId, MapJSONMonster monster) {
}