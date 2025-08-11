package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

public record PlayerStatsView(
        ExpView expView,
        short strength,
        short meleeWeaponUseTechnique,
        short shieldUsageTechnique,
        short reflex,
        short precision,
        short meleeAttackSpeed,
        short walkSpeed,
        short capacity,
        byte loadPercent
) {
}
