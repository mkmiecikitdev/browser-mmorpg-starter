package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

public record CreatureView(
        short id,
        byte typeId,
        String name,
        Direction standDirection,
        Direction walkDirection,
        short currentHp,
        short allHp,
        PositionView position) {
}
