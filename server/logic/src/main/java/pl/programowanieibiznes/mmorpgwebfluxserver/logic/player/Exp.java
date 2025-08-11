package pl.programowanieibiznes.mmorpgwebfluxserver.logic.player;

import pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle.FightFunc;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ExpView;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PlayerSnapshot;

public record Exp(short level,
                  long currentExp,
                  short abilityPoints) {

    private static final short ABILITY_POINTS_FOR_NEXT_LVL = 5;

    public static final Exp INIT = new Exp((short) 1, 0, (short) 5);

    public static Exp of(PlayerSnapshot playerSnapshot) {
        return new Exp(playerSnapshot.level(), playerSnapshot.currentExp(), playerSnapshot.abilityPoints());
    }

    public Exp addExp(long gainedExp) {
        final var newExp = currentExp + gainedExp;
        short newLevel = 1;
        while (FightFunc.expFun(newLevel) <= newExp) {
            newLevel++;
        }

        newLevel--;

        return new Exp(
                newLevel,
                newExp,
                (short) (abilityPoints + ((newLevel - level) * ABILITY_POINTS_FOR_NEXT_LVL))
        );
    }

    public long currentExpToNextLvl() {
        return FightFunc.expFun(nextLvl()) - currentExp;
    }

    public long allExpToNextLvl() {
        return FightFunc.expFun(nextLvl()) - FightFunc.expFun(level);
    }

    public boolean hasAbilityPoints() {
        return abilityPoints > 0;
    }

    public Exp decrementAbilityPoints() {
        return new Exp(level, currentExp, (short) (abilityPoints - 1));
    }

    public ExpView toVisibleObject() {
        return new ExpView(level, currentExp, currentExpToNextLvl(), allExpToNextLvl(), abilityPoints);
    }

    private short nextLvl() {
        return (short) (level + 1);
    }
}
