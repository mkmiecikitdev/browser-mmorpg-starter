package pl.programowanieibiznes.mmorpgwebfluxserver.logic.player;

import pl.programowanieibiznes.mmorpgwebfluxserver.logic.abilities.Abilities;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature.Creature;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature.CurrentHealth;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.fight.Fight;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.*;

import java.util.Optional;

import static pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle.BalanceFactors.HEALTH_INCREMENT_POINT;

public class Player extends Creature {

    private static final byte PLAYER_TYPE_ID = (byte) 0x00;

    private final Position respPosition;

    private Exp exp;

    private Player(short id, String name, Direction standDirection, Direction walkDirection, Position position, Abilities abilities, Exp exp, CurrentHealth currentHealth, Position respPosition) {
        super(id, PLAYER_TYPE_ID, name, standDirection, walkDirection, position, abilities, new Fight(), currentHealth, true);
        this.exp = exp;
        this.respPosition = respPosition;
    }

    public Player(short id, String username, Position position) {
        this(
                id,
                username,
                Direction.DOWN,
                null,
                position,
                Abilities.INIT,
                Exp.INIT,
                new CurrentHealth(Abilities.INIT.fullHealth()),
                position
        );
    }

    public Player(PlayerSnapshot playerSnapshot, String username) {
        this(
                playerSnapshot.id(),
                username,
                playerSnapshot.standDirection(),
                null,
                new Position(playerSnapshot.posX(), playerSnapshot.posY()),
                Abilities.of(playerSnapshot),
                Exp.of(playerSnapshot),
                new CurrentHealth(playerSnapshot.currentHealth()),
                new Position(playerSnapshot.respPosX(), playerSnapshot.respPosY())
        );
    }

    public boolean rotateAndCheckSuccess(Direction rotateDirection) {
        if (getCurrentStandDirection() == rotateDirection) {
            return false;
        }

        if (isWalking()) {
            nextStandDirection = rotateDirection;
            return false;
        }

        rotate(rotateDirection);
        clearPlannedSteps();
        nextStandDirection = null;
        return true;
    }

    public void finishWalk() {
        Optional.ofNullable(nextStandDirection)
                .ifPresentOrElse(super::finishWalk, super::finishWalk);
        clearPlannedSteps();
        nextStandDirection = null;
    }

    public short calculateAllItemsWeight() { // todo introduce inventory
        return (short) (getMeleeWeaponStats().weight() + getShieldStats().weight());
    }


    public void addExp(long gainedExp) {
        this.exp = exp.addExp(gainedExp);
    }

    public long getExpForKill() {
        return Math.round(10 + this.exp.currentExp() * 0.1);
    }

    @Override
    public void executeAfterKillActions(Creature defender) {
        super.executeAfterKillActions(defender);
        addExp(defender.getExpForKill());
    }

    @Override
    public void executeAfterDeadActions() {
        // decrease abilities etc
        this.currentHealth = new CurrentHealth(this.abilities.fullHealth());
        this.updatePosition(this.respPosition);
    }

    public PlayerStatsView toPlayerStatsVisibleObject() {
        return new PlayerStatsView(
                exp.toVisibleObject(),
                abilities.strength(),
                abilities.meleeWeaponUseTechnique(),
                abilities.shieldUsageTechnique(),
                abilities.reflex(),
                abilities.precision(),
                abilities.meleeAttackSpeed(),
                abilities.walkSpeed(),
                abilities.capacity(),
                (byte) Math.round(calculateLoad() * 100)
        );
    }

    public ExpView toExpViewVisibleObject() {
        return exp.toVisibleObject();
    }

    public boolean hasAbilityPoints() {
        return exp.hasAbilityPoints();
    }

    public short increaseAbility(AbilityType abilityType) {
        final var oldVal = this.abilities.getAbilityValue(abilityType);
        this.abilities = abilities.increaseAbility(abilityType);
        final var newVal = this.abilities.getAbilityValue(abilityType);

        if (abilityType == AbilityType.HEALTH) {
            this.addCurrentHealth(HEALTH_INCREMENT_POINT);
        }

        this.exp = this.exp.decrementAbilityPoints();
        return (short) (newVal - oldVal);
    }

    public short getAbilityValue(AbilityType abilityType) {
        return this.abilities.getAbilityValue(abilityType);
    }

    public PlayerSnapshot toSnapshot() {
        return new PlayerSnapshot(
                getId(),
                Optional.ofNullable(getCurrentStandDirection())
                        .orElseGet(this::getCurrentWalkDirection),
                getPosition().x(),
                getPosition().y(),
                respPosition.x(),
                respPosition.y(),
                abilities.strength(),
                abilities.meleeWeaponUseTechnique(),
                abilities.shieldUsageTechnique(),
                abilities.reflex(),
                abilities.precision(),
                abilities.fullHealth(),
                getCurrentHealth().value(),
                abilities.meleeAttackSpeed(),
                abilities.walkSpeed(),
                exp.level(),
                exp.currentExp(),
                exp.abilityPoints()
        );
    }

    @Override
    protected double lightness() {
        return 1 - calculateLoad();
    }

    @Override
    protected double slowDownFactor() {
        return 1 + calculateLoad();
    }

    private double calculateLoad() {
        return ((double) calculateAllItemsWeight() / abilities.capacity());
    }
}
