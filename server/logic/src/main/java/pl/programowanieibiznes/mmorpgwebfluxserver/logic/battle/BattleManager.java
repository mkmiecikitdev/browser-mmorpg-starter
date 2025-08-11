package pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle;

import pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature.Creature;

import java.util.Random;

import static pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle.BalanceFactors.*;
import static pl.programowanieibiznes.mmorpgwebfluxserver.logic.log.LogHelper.log;

public class BattleManager {

    private static final Random RANDOM = new Random();


    public AttackResult calculateHit(Creature attacker, Creature defender) {
        log("-----START ATTACK------");
        final var chanceOfHitting = calculateTheChanceOfHitting(attacker, defender);
        log("CHANCE OF HITTING: " + chanceOfHitting);

        if (chanceOfHitting < RANDOM.nextDouble()) {
            return AttackResult.missed();
        }

        final var chanceOfCriticalHit = calculateTheChanceOfCriticalHit(attacker);
        log("CHANCE OF CRITICAL HIT: " + chanceOfCriticalHit);

        final var meleeWeaponTechniquePoints = attacker.calculateMeleeWeaponTechniquePoints();
        log("MELEE WEAPON TECHNIQUE POINTS: " + meleeWeaponTechniquePoints);

        final var defenderArmorPoints = defender.getArmorPoints();
        log("DEFENDER ARMOR POINTS: " + defenderArmorPoints);

        if (chanceOfCriticalHit > RANDOM.nextDouble()) {
            return criticalAttack(attacker, meleeWeaponTechniquePoints, defenderArmorPoints);
        }

        log("NORMAL HIT!");
        final var normalAttackPoints = attacker.calculateAttackPoints(false, meleeWeaponTechniquePoints);
        log("NORMAL ATTACK POINTS: " + normalAttackPoints);

        final var chanceOfMeleeWeaponDefense = calculateTheChanceOfMeleeWeaponDefense(attacker, defender);
        log("CHANCE OF MELEE WEAPON DEFENSE: " + chanceOfMeleeWeaponDefense);

        if (chanceOfMeleeWeaponDefense > RANDOM.nextDouble()) {
            return defenseByMeleeWeapon(normalAttackPoints, defender, defenderArmorPoints);
        }

        final var chanceOfShieldDefense = calculateTheChanceOfShieldDefense(attacker, defender);
        log("CHANCE OF SHIELD DEFENSE: " + chanceOfShieldDefense);

        if (chanceOfShieldDefense > RANDOM.nextDouble()) {
            return defenseByShield(normalAttackPoints, defender, defenderArmorPoints);
        }

        log("RESULT: NORMAL ATTACK ON ARMOR");
        final var finalHitsAfterNormalAttackOnArmor = (short) (normalAttackPoints - defender.getArmorPoints());
        log("FINAL HITS AFTER NORMAL ATTACK ON ARMOR: " + finalHitsAfterNormalAttackOnArmor);

        if (finalHitsAfterNormalAttackOnArmor > 0) {
            return AttackResult.hit(finalHitsAfterNormalAttackOnArmor);
        }

        return AttackResult.hitZero();
    }

    private AttackResult criticalAttack(Creature attacker, double meleeWeaponTechniquePoints, short defenderArmorPoints) {
        log("CRITICAL ATTACK!");
        final var criticAttackPoints = attacker.calculateAttackPoints(true, meleeWeaponTechniquePoints);
        log("CRITICAL ATTACK POINTS: " + criticAttackPoints);

        final var finalHitsAfterCriticalAttack = (short) Math.round(criticAttackPoints - defenderArmorPoints);
        log("FINAL HITS AFTER CRITICAL ATTACK: " + finalHitsAfterCriticalAttack);

        if (finalHitsAfterCriticalAttack > 0) {
            return AttackResult.criticHit(finalHitsAfterCriticalAttack);
        }

        return AttackResult.criticHitZero();
    }

    private AttackResult defenseByMeleeWeapon(double normalAttackPoints, Creature defender, short defenderArmorPoints) {
        log("DEFENSE BY WEAPON!");
        final var defenseByMeleeWeaponPoints = defender.calculateDefenseByMeleeWeaponPoints();
        log("DEFENSE BY WEAPON POINTS: " + defenseByMeleeWeaponPoints);

        final var finalHitsAfterNormalAttack = (short) Math.round(normalAttackPoints - defenseByMeleeWeaponPoints - defenderArmorPoints);
        log("FINAL HITS AFTER NORMAL ATTACK ON WEAPON: " + finalHitsAfterNormalAttack);

        if (finalHitsAfterNormalAttack > 0) {
            return AttackResult.hit(finalHitsAfterNormalAttack);
        }

        return AttackResult.hitZero();
    }

    private AttackResult defenseByShield(double normalAttackPoints, Creature defender, short defenderArmorPoints) {
        log("DEFENSE BY SHIELD!");
        final var defenseByShieldPoints = defender.calculateDefenseByShieldPoints();
        log("DEFENCE BY SHIELD POINTS: " + defenseByShieldPoints);

        final var finalHitsAfterNormalAttack = (short) Math.round(normalAttackPoints - defenseByShieldPoints - defenderArmorPoints);
        log("FINAL HITS AFTER NORMAL ATTACK ON SHIELD: " + finalHitsAfterNormalAttack);

        if (finalHitsAfterNormalAttack > 0) {
            return AttackResult.hit(finalHitsAfterNormalAttack);
        }

        return AttackResult.hitZero();
    }

    private double calculateTheChanceOfHitting(Creature attacker, Creature defender) {
        final var diff = BalanceFactors.ATTACKER_ADVANTAGE_FACTOR + attacker.calculateReflexPoints() - defender.calculateReflexPoints();
        log("CHANCE OF HITTING POINTS DIFF: " + diff);
        return FightFunc.sigmoid(diff * SIGMOID_HIT_CHANCE_FACTOR);
    }

    private double calculateTheChanceOfMeleeWeaponDefense(Creature attacker, Creature defender) {
        final var diff = defender.calculateMeleeWeaponTechniquePoints() - BalanceFactors.ATTACKER_ADVANTAGE_FACTOR - attacker.calculateMeleeWeaponTechniquePoints();
        log("CHANCE OF MELEE WEAPON DEFENCE POINTS DIFF: " + diff);
        return FightFunc.sigmoid(diff * SIGMOID_WEAPON_DEFENCE_CHANCE_FACTOR);
    }

    private double calculateTheChanceOfShieldDefense(Creature attacker, Creature defender) {
        final var diff = defender.calculateShieldUsageTechniquePoints() - BalanceFactors.ATTACKER_ADVANTAGE_FACTOR - attacker.calculateMeleeWeaponTechniquePoints();
        log("CHANCE OF SHIELD DEFENCE POINTS DIFF: " + diff);
        return FightFunc.sigmoid(diff * SIGMOID_SHIELD_DEFENCE_CHANCE_FACTOR);
    }

    private double calculateTheChanceOfCriticalHit(Creature attacker) {
        final var criticalHitChancePoints = attacker.calculateCriticalHitChancePoints();
        log("CRITICAL HIT CHANCE POINTS: " + criticalHitChancePoints);
        return FightFunc.scaledLogistic(criticalHitChancePoints * SCALED_LOGISTIC_CRITICAL_HIT_CHANCE_FACTOR);
    }
}
