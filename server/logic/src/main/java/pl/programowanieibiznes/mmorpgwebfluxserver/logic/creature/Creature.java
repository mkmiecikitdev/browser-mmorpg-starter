package pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature;

import lombok.Getter;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.abilities.Abilities;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle.FightFunc;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle.MeleeWeaponStats;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle.ShieldStats;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.common.IdentifiableObject;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.fight.Fight;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.items.Corpse;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.CreatureView;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Direction;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.IdsSequencer;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;

import static pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle.BalanceFactors.*;


@Getter
public abstract class Creature extends IdentifiableObject {

    private Direction currentStandDirection;
    private Direction currentWalkDirection;

    protected Direction nextStandDirection = null;
    private final Queue<Direction> plannedSteps = new ArrayDeque<>();

    private final String name;
    protected CurrentHealth currentHealth;
    private Fight fight;
    protected Abilities abilities;
    private final Set<Short> aggressorsIds;
    private final boolean canBeAttacked;

    public Creature(short id, byte typeId, String name, Direction currentStandDirection, Direction currentWalkDirection, Position position, Abilities abilities, Fight fight, CurrentHealth currentHealth, boolean canBeAttacked) {
        super(id, typeId, position);
        this.currentStandDirection = currentStandDirection;
        this.currentWalkDirection = currentWalkDirection;
        this.name = name;
        this.currentHealth = currentHealth;
        this.fight = fight;
        this.abilities = abilities;
        this.canBeAttacked = canBeAttacked;
        this.aggressorsIds = new HashSet<>();
    }


    public void rotate(Direction standDirection) {
        this.currentWalkDirection = null;
        this.currentStandDirection = standDirection;
    }

    public void startWalk() {
        this.currentWalkDirection = this.plannedSteps.poll();
        this.currentStandDirection = null;
    }

    public void planWalk(Direction nextWalkDirection) {
        this.plannedSteps.clear();
        this.plannedSteps.add(nextWalkDirection);
    }

    public void finishWalk(Direction newStandDirection) {
        this.plannedSteps.clear();
        this.currentWalkDirection = null;
        this.currentStandDirection = newStandDirection;
    }

    public void finishWalk() {
        finishWalk(Optional.ofNullable(currentWalkDirection).orElse(currentStandDirection));
    }

    public boolean hasPlannedNextWalk() {
        return !plannedSteps.isEmpty();
    }

    public void registerSteps(Queue<Direction> steps) {
        this.plannedSteps.clear();
        this.plannedSteps.addAll(steps);
    }

    public boolean isWalking() {
        return Objects.nonNull(currentWalkDirection);
    }

    public Optional<Position> getNextPosition() {
        if (this.plannedSteps.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(getPosition().moveBy(this.plannedSteps.peek()));
    }

    public boolean hasTarget() {
        return this.fight.hasTarget();
    }

    public short getTargetId() {
        return this.fight.targetId();
    }

    public void setNewTarget(short playerToAttackId) {
        this.fight = this.fight.setNewTarget(playerToAttackId);
    }

    public void clearTarget() {
        this.fight = this.fight.clearTarget();
    }

    public void doHit() {
        this.fight = this.fight.doHit();
    }

    public boolean isReadyToAttack() {
        return !this.fight.isWaitingFotNextHit();
    }

    public void finishWaitForNextHit() {
        this.fight = this.fight.finishWaitForNextHit();
    }

    public short takeHit(short hit) {
        final var oldCurrentHp = this.currentHealth.value();
        this.currentHealth = this.currentHealth.minus(hit);
        return (short) Math.min(hit, oldCurrentHp);
    }

    public boolean isDead() {
        return this.currentHealth.isZero();
    }

    public MeleeWeaponStats getMeleeWeaponStats() { // todo make better later
        return MeleeWeaponStats.STANDARD_WEAPON;
    }

    public ShieldStats getShieldStats() { // todo make better later
        return ShieldStats.STANDARD_SHIELD;
    }

    public short addCurrentHealth(short dHp) {
        final var addingHp = (short) Math.min(dHp, this.abilities.fullHealth() - this.currentHealth.value());
        this.currentHealth = this.currentHealth.add(addingHp);
        return addingHp;
    }

    public short getArmorPoints() {
        return 5;
    }

    public Corpse createCorpse(IdsSequencer idsSequencer) {
        return new Corpse(idsSequencer.nextItemId(), getPosition());
    }

    public CreatureView toCreatureView() {
        return new CreatureView(
                getId(),
                getTypeId(),
                getName(),
                currentStandDirection,
                currentWalkDirection,
                currentHealth.value(),
                abilities.fullHealth(),
                getPosition().toVisibleObject()
        );
    }

    public Duration calculateAttackCooldownTime() {
        return Duration.ofMillis(Math.round(slowDownFactor() * getMeleeWeaponStats().usageSpeed() * FightFunc.exponentialDecayFun(abilities.realMeleeAttackSpeed()) * BASE_MELEE_ATTACK__IN_MILLIS));
    }

    public boolean canAttack() {
        return this.fight.canAttack(calculateAttackCooldownTime());
    }

    public void addAggressor(short aggressorId) {
        this.aggressorsIds.add(aggressorId);
    }

    public void removeAggressor(short aggressorId) {
        this.aggressorsIds.remove(aggressorId);
    }

    public Set<Short> getAggressors() {
        return this.aggressorsIds;
    }

    public Duration calculateTimeLeftToHit() {
        return this.getFight().calculateTimeLeftToHit(calculateAttackCooldownTime());
    }

    public double calculateReflexPoints() {
        return FightFunc.randomFactor() * abilities.realReflex() * lightness();
    }

    public double calculateCriticalHitChancePoints() {
        return FightFunc.randomFactor() * getMeleeWeaponStats().criticalHitChancePoints() * abilities.realPrecision();
    }

    public double calculateMeleeWeaponTechniquePoints() {
        return FightFunc.randomFactor() * abilities.realMeleeWeaponUseTechnique();
    }

    public double calculateShieldUsageTechniquePoints() {
        return FightFunc.randomFactor() * abilities.realShieldUseTechnique();
    }

    public double calculateAttackPoints(boolean critic, double finalMeleeWeaponTechniquePoints) {
        final var weaponStats = getMeleeWeaponStats();
        final var characterStats = getAbilities();

        return weaponStats.attack() *
                (critic ? weaponStats.criticalHitMultiplier() : 1) *
                (MELEE_TECHNIQUE_IMPACT * finalMeleeWeaponTechniquePoints + FightFunc.randomFactor() * STRENGTH_HIT_IMPACT * characterStats.realStrength()) /
                (MELEE_TECHNIQUE_IMPACT + STRENGTH_HIT_IMPACT);
    }

    public double calculateDefenseByMeleeWeaponPoints() {
        final var weaponStats = getMeleeWeaponStats();
        final var characterStats = getAbilities();

        return weaponStats.defense() *
                (FightFunc.randomFactor() * MELEE_TECHNIQUE_IMPACT * characterStats.realMeleeWeaponUseTechnique() +
                        FightFunc.randomFactor() * STRENGTH_HIT_IMPACT * characterStats.realStrength()) /
                (MELEE_TECHNIQUE_IMPACT + STRENGTH_HIT_IMPACT);
    }

    public double calculateDefenseByShieldPoints() {
        final var shieldStats = getShieldStats();
        final var characterStats = getAbilities();

        return shieldStats.defense() *
                (FightFunc.randomFactor() * MELEE_TECHNIQUE_IMPACT * characterStats.realMeleeWeaponUseTechnique() +
                        FightFunc.randomFactor() * STRENGTH_HIT_IMPACT * characterStats.realStrength()) /
                (MELEE_TECHNIQUE_IMPACT + STRENGTH_HIT_IMPACT);
    }

    public Duration calculateWalkTime(BigDecimal tileSlowdownFactor) {
        return Duration.ofMillis(Math.round(tileSlowdownFactor.doubleValue() * slowDownFactor() * FightFunc.exponentialDecayFun(abilities.realWalkSpeed()) * BASE_WALK_TIME_IN_MILLIS));
    }

    abstract public long getExpForKill();

    public void executeAfterKillActions(Creature defender) {
        clearTarget();
    }

    abstract protected double slowDownFactor();

    abstract protected double lightness();

    public abstract void executeAfterDeadActions();

    public boolean shouldBeNotified() {
        return IdsSequencer.isPlayerId(getId());
    } // todo probably remote this method

    public boolean canBeAttacked() {
        return this.canBeAttacked;
    }

    protected void clearPlannedSteps() {
        this.plannedSteps.clear();
    }
}
