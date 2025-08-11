package pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle;

public record ShieldStats(
        short defense,
        short weight
) {

    public static ShieldStats STANDARD_SHIELD = new ShieldStats(
            (short) 10,
            (short) 10
    );

    public static ShieldStats NO_SHIELD = new ShieldStats(
            (short) 0,
            (short) 0
    );
}
