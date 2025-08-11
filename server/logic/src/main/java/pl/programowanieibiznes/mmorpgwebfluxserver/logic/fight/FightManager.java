package pl.programowanieibiznes.mmorpgwebfluxserver.logic.fight;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle.BattleManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature.Creature;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.dead.DeadManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.SpectatorsCalculator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ClientsNotificator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.GameTasksScheduler;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class FightManager {

    private final GameState gameState;
    private final SpectatorsCalculator spectatorsCalculator;
    private final ClientsNotificator clientsNotificator;
    private final GameTasksScheduler gameTasksScheduler;
    private final DeadManager deadManager;
    private final BattleManager battleManager;

    public void setNewTarget(Creature attacker, Creature defender) {
        attacker.setNewTarget(defender.getId());
        defender.addAggressor(attacker.getId());

        if (attacker.shouldBeNotified()) {
            clientsNotificator.showNewTarget(attacker.getId(), defender.getId());
        }
    }

    public void startAttack(Creature attacker, Creature defender) {
        if (attacker.canAttack()) {
            doHit(attacker, defender);
            if (defender.isDead()) {
                clearTarget(attacker);
                deadManager.deadCreature(attacker, defender);
                return;
            }

            gameTasksScheduler.schedule(new GameTasksScheduler.Task(
                    attacker.calculateAttackCooldownTime(),
                    () -> scheduleNextAttack(attacker.getId(), defender.getId()))
            );
        } else {
            gameTasksScheduler.schedule(new GameTasksScheduler.Task(
                    attacker.calculateTimeLeftToHit(),
                    () -> scheduleNextAttack(attacker.getId(), defender.getId()))
            );
        }
    }

    public boolean hasAlreadyThisTarget(Creature attacker, Set<Short> creaturesIdsFromAttackedField) {
        return attacker.hasTarget() && creaturesIdsFromAttackedField.contains(attacker.getTargetId());
    }

    public void clearTarget(Creature attacker) {
        if (!attacker.hasTarget()) {
            return;
        }

        gameState.getCreatureById(attacker.getTargetId())
                .ifPresent(it -> it.removeAggressor(attacker.getId()));

        attacker.clearTarget();

        if (attacker.shouldBeNotified()) {
            clientsNotificator.showClearTarget(attacker.getId());
        }
    }

    public void resumePossibleFights(Creature creature) {
        creature.getPosition().nearbyPositions()
                .stream()
                .map(gameState::getCreaturesByPosition)
                .flatMap(Collection::stream)
                .forEach(otherPlayer -> {
                    if (creature.isReadyToAttack() && creature.hasTarget() && creature.getTargetId() == otherPlayer.getId()) {
                        startAttack(creature, otherPlayer);
                    }

                    if (otherPlayer.isReadyToAttack() && otherPlayer.hasTarget() && otherPlayer.getTargetId() == creature.getId()) {
                        startAttack(otherPlayer, creature);
                    }
                });

        if (creature.hasTarget()) {
            gameState.getCreatureById(creature.getTargetId())
                    .ifPresentOrElse(target -> {
                        if (!creature.getPosition().isVisible(target.getPosition())) {
                            targetLoss(creature);
                        }
                    }, () -> targetLoss(creature));
        }

        creature.getAggressors()
                .stream()
                .map(gameState::getCreatureById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet())
                .forEach(aggressor -> {
                    if (!aggressor.getPosition().isVisible(creature.getPosition())) {
                        targetLoss(aggressor);
                    }
                });
    }

    private void scheduleNextAttack(short attackerId, short defenderId) {
        gameState.getCreatureById(defenderId)
                .ifPresentOrElse(attackedPlayer -> gameState.getCreatureById(attackerId)
                                .ifPresent(currentPlayer -> attackIfCurrentPlayerStandsNextToTarget(currentPlayer, attackedPlayer)),
                        () -> stopAttackIfCurrentPlayerIsLogIn(attackerId));
    }

    private void stopAttackIfCurrentPlayerIsLogIn(short attackerId) {
        gameState.getCreatureById(attackerId)
                .ifPresent(this::targetLoss);
    }

    private void attackIfCurrentPlayerStandsNextToTarget(Creature attacker, Creature defender) {
        if (!hasAlreadyThisTarget(attacker, Set.of(defender.getId()))) {
            return;
        }

        if (!attacker.getPosition().isVisible(defender.getPosition())) {
            targetLoss(attacker);
            return;
        }

        if (attacker.getPosition().isNextTo(defender.getPosition())) {
            doHit(attacker, defender);
            if (defender.isDead()) {
                clearTarget(attacker);
                deadManager.deadCreature(attacker, defender);
                return;
            }

            gameTasksScheduler.schedule(new GameTasksScheduler.Task(
                    attacker.calculateAttackCooldownTime(),
                    () -> scheduleNextAttack(attacker.getId(), defender.getId()))
            );

            return;
        }

        attacker.finishWaitForNextHit();
    }

    private void targetLoss(Creature attacker) {
        if (!attacker.hasTarget()) {
            return;
        }

        gameState.getCreatureById(attacker.getTargetId())
                .ifPresent(it -> it.removeAggressor(attacker.getId()));

        attacker.clearTarget();

        if (attacker.shouldBeNotified()) {
            clientsNotificator.showTargetLoss(attacker.getId());
        }
    }

    private void doHit(Creature attacker, Creature defender) {
        final var attackResult = battleManager.calculateHit(attacker, defender);
        final var hitPoints = defender.takeHit(attackResult.hitPoints()); // todo type of result
        attacker.doHit();
        clientsNotificator.showNewHealth(spectatorsCalculator.calculateForPos(defender.getPosition()), defender.getId(), defender.getCurrentHealth().value(), defender.getAbilities().fullHealth(), (short) -hitPoints);
    }
}
