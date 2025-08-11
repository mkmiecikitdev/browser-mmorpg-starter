package pl.programowanieibiznes.mmorpgwebfluxserver.logic.abilities;

import pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle.FightFunc;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.AbilityType;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PlayerSnapshot;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import static pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle.BalanceFactors.*;

public record Abilities(
        short strength,
        short meleeWeaponUseTechnique,
        short shieldUsageTechnique,
        short reflex,
        short precision,
        short fullHealth,
        short meleeAttackSpeed,
        short walkSpeed
) {

    private static final Map<AbilityType, Function<Abilities, Abilities>> ABILITY_UPGRADE_MAP;
    private static final Map<AbilityType, Function<Abilities, Short>> ABILITY_VALUE_MAP;

    static {
        ABILITY_UPGRADE_MAP = new EnumMap<>(AbilityType.class);
        ABILITY_VALUE_MAP = new EnumMap<>(AbilityType.class);

        ABILITY_UPGRADE_MAP.put(AbilityType.HEALTH, stats -> new Abilities(
                stats.strength(),
                stats.meleeWeaponUseTechnique(),
                stats.shieldUsageTechnique(),
                stats.reflex(),
                stats.precision(),
                (short) (stats.fullHealth() + HEALTH_INCREMENT_POINT),
                stats.meleeAttackSpeed(),
                stats.walkSpeed()
        ));

        ABILITY_UPGRADE_MAP.put(AbilityType.STRENGTH, stats -> new Abilities(
                (short) (stats.strength() + 1),
                stats.meleeWeaponUseTechnique(),
                stats.shieldUsageTechnique(),
                stats.reflex(),
                stats.precision(),
                stats.fullHealth(),
                stats.meleeAttackSpeed(),
                stats.walkSpeed()
        ));

        ABILITY_UPGRADE_MAP.put(AbilityType.MELEE_TECHNIQUE, stats -> new Abilities(
                stats.strength(),
                (short) (stats.meleeWeaponUseTechnique() + 1),
                stats.shieldUsageTechnique(),
                stats.reflex(),
                stats.precision(),
                stats.fullHealth(),
                stats.meleeAttackSpeed(),
                stats.walkSpeed()
        ));

        ABILITY_UPGRADE_MAP.put(AbilityType.MELEE_ATTACK_SPEED, stats -> new Abilities(
                stats.strength(),
                stats.meleeWeaponUseTechnique(),
                stats.shieldUsageTechnique(),
                stats.reflex(),
                stats.precision(),
                stats.fullHealth(),
                (short) (stats.meleeAttackSpeed() + 1),
                stats.walkSpeed()
        ));

        ABILITY_UPGRADE_MAP.put(AbilityType.SHIELD_TECHNIQUE, stats -> new Abilities(
                stats.strength(),
                stats.meleeWeaponUseTechnique(),
                (short) (stats.shieldUsageTechnique() + 1),
                stats.reflex(),
                stats.precision(),
                stats.fullHealth(),
                stats.meleeAttackSpeed(),
                stats.walkSpeed()
        ));

        ABILITY_UPGRADE_MAP.put(AbilityType.REFLEX, stats -> new Abilities(
                stats.strength(),
                stats.meleeWeaponUseTechnique(),
                stats.shieldUsageTechnique(),
                (short) (stats.reflex() + 1),
                stats.precision(),
                stats.fullHealth(),
                stats.meleeAttackSpeed(),
                stats.walkSpeed()
        ));

        ABILITY_UPGRADE_MAP.put(AbilityType.PRECISION, stats -> new Abilities(
                stats.strength(),
                stats.meleeWeaponUseTechnique(),
                stats.shieldUsageTechnique(),
                stats.reflex(),
                (short) (stats.precision() + 1),
                stats.fullHealth(),
                stats.meleeAttackSpeed(),
                stats.walkSpeed()
        ));

        ABILITY_UPGRADE_MAP.put(AbilityType.WALKING_SPEED, stats -> new Abilities(
                stats.strength(),
                stats.meleeWeaponUseTechnique(),
                stats.shieldUsageTechnique(),
                stats.reflex(),
                stats.precision(),
                stats.fullHealth(),
                stats.meleeAttackSpeed(),
                (short) (stats.walkSpeed() + 1)
        ));

        ABILITY_VALUE_MAP.put(AbilityType.HEALTH, Abilities::fullHealth);
        ABILITY_VALUE_MAP.put(AbilityType.STRENGTH, Abilities::strength);
        ABILITY_VALUE_MAP.put(AbilityType.MELEE_TECHNIQUE, Abilities::meleeWeaponUseTechnique);
        ABILITY_VALUE_MAP.put(AbilityType.MELEE_ATTACK_SPEED, Abilities::meleeAttackSpeed);
        ABILITY_VALUE_MAP.put(AbilityType.SHIELD_TECHNIQUE, Abilities::shieldUsageTechnique);
        ABILITY_VALUE_MAP.put(AbilityType.REFLEX, Abilities::reflex);
        ABILITY_VALUE_MAP.put(AbilityType.PRECISION, Abilities::precision);
        ABILITY_VALUE_MAP.put(AbilityType.WALKING_SPEED, Abilities::walkSpeed);
    }

    public static Abilities INIT = new Abilities(
            1,
            1,
            1,
            1,
            1,
            100,
            1,
            1
    );

    public Abilities(int strength,
                     int meleeWeaponUseTechnique,
                     int shieldUsageTechnique,
                     int reflex,
                     int precision,
                     int fullHealth,
                     int meleeAttackSpeed,
                     int walkSpeed) {
        this((short) strength, (short) meleeWeaponUseTechnique, (short) shieldUsageTechnique, (short) reflex, (short) precision, (short) fullHealth, (short) meleeAttackSpeed, (short) walkSpeed);
    }

    public static Abilities of(PlayerSnapshot playerSnapshot) {
        return new Abilities(
                playerSnapshot.strength(),
                playerSnapshot.meleeWeaponUseTechnique(),
                playerSnapshot.shieldUsageTechnique(),
                playerSnapshot.reflex(),
                playerSnapshot.precision(),
                playerSnapshot.fullHealth(),
                playerSnapshot.meleeAttackSpeed(),
                playerSnapshot.walkSpeed()
        );
    }

    public double realStrength() {
        return FightFunc.statsLogarithm(strength);
    }

    public double realMeleeWeaponUseTechnique() {
        return FightFunc.statsLogarithm(meleeWeaponUseTechnique);
    }

    public double realShieldUseTechnique() {
        return FightFunc.statsLogarithm(shieldUsageTechnique);
    }

    public double realReflex() {
        return FightFunc.statsLogarithm(reflex);
    }

    public double realPrecision() {
        return FightFunc.statsLogarithm(precision);
    }

    public double realMeleeAttackSpeed() {
        return FightFunc.statsLogarithm(meleeAttackSpeed);
    }

    public double realWalkSpeed() {
        return FightFunc.statsLogarithm(walkSpeed);
    }

    public short capacity() {
        return (short) ((realStrength() - 1) * CAPACITY_PER_REAL_STRENGTH + INIT_CAPACITY);
    }

    public Abilities increaseAbility(AbilityType abilityType) {
        return ABILITY_UPGRADE_MAP.get(abilityType).apply(this);
    }

    public short getAbilityValue(AbilityType abilityType) {
        return ABILITY_VALUE_MAP.get(abilityType).apply(this);
    }
}


