package pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle;

public record MeleeWeaponStats(
        short attack,
        short defense,
        short criticalHitChancePoints,
        double criticalHitMultiplier,
        short usageSpeed,
        short weight
) {

    public static MeleeWeaponStats STANDARD_WEAPON = new MeleeWeaponStats(
            (short) 10,
            (short) 10,
            (short) 10,
            3,
            (short) 10,
            (short) 10
    );

    public static MeleeWeaponStats FIST = new MeleeWeaponStats(
            (short) 1,
            (short) 1,
            (short) 20,
            1.5,
            (short) 15,
            (short) 0
    );
}
