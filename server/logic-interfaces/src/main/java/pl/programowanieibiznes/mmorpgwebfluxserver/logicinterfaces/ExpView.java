package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

public record ExpView(
        short level,
        long currentExp,
        long currentExpToNextLvl,
        long allExpToNextLvl,
        short abilityPoints
) {
}
