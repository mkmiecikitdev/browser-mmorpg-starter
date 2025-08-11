package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

public record PlayerSnapshot(
        short id,
        Direction standDirection,

        short posX,
        short posY,

        short respPosX,
        short respPosY,

        short strength,
        short meleeWeaponUseTechnique,
        short shieldUsageTechnique,
        short reflex,
        short precision,
        short fullHealth,
        short currentHealth,
        short meleeAttackSpeed,
        short walkSpeed,

        short level,
        long currentExp,
        short abilityPoints
) {
}
