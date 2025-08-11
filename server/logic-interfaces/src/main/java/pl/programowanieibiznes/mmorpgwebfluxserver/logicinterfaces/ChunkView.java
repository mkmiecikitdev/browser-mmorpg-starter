package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

public record ChunkView(FieldView[][] map, short offsetX, short offsetY, short offsetZ) {
}
