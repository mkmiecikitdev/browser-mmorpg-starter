package pl.programowanieibiznes.mmorpgwebfluxserver.logic.walk;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature.Creature;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.fight.FightManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.SpectatorsCalculator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.pathfinding.PathFinder;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ClientsNotificator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Direction;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.GameTasksScheduler;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.IdsSequencer;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
public class WalkManager {

    private final GameState gameState;
    private final ClientsNotificator clientsNotificator;
    private final GameTasksScheduler gameTasksScheduler;
    private final SpectatorsCalculator spectatorsCalculator;
    private final FightManager fightManager;
    private final PathFinder pathFinder;

    public void playerLongWalk(short executorId, Position finalPosition) {
        gameState.getPlayerById(executorId)
                .ifPresent(player -> {
                    if (player.isWalking()) {
                        player.finishWalk();
                        return;
                    }

                    pathFinder.findPath(player.getPosition(), finalPosition)
                            .ifPresentOrElse(steps -> {
                                player.registerSteps(steps);
                                startWalk(player, null);
                            }, () -> {
                                System.out.println("no steps");
                                // todo maybe some communicate
                            });
                });
    }

    public void playerWalk(short executorId, Direction walkDirection) {
        gameState.getPlayerById(executorId)
                .ifPresent(player -> walk(player, walkDirection, null));
    }

    public void monsterWalk(short executorId, Direction walkDirection, Runnable finalAction) {
        gameState.getMonsterById(executorId)
                .ifPresent(monster -> walk(monster, walkDirection, finalAction));
    }

    public void rotate(short executorId, Direction newStandDirection) {
        gameState.getPlayerById(executorId)
                .ifPresent(player -> {
                    if (player.rotateAndCheckSuccess(newStandDirection)) {
                        clientsNotificator.showRotate(spectatorsCalculator.calculateForPos(player.getPosition()), player.toCreatureView());
                    }
                });
    }

    private void walk(Creature creature, Direction walkDirection, Runnable finalAction) {
        if (creature.isWalking()) {
            creature.planWalk(walkDirection);
        } else {
            creature.registerSteps(new ArrayDeque<>(List.of(walkDirection)));
            startWalk(creature, finalAction);
        }
    }

    private void startWalk(Creature creature, Runnable finalAction) {
        creature.getNextPosition()
                .ifPresentOrElse(newPos -> {
                    if (canWalkTo(newPos)) {
                        final var walkTime = creature.calculateWalkTime(gameState.getFieldByPosition(creature.getPosition()).getSlowdownFactor());
                        creature.startWalk();
                        clientsNotificator.showStartWalk(spectatorsCalculator.calculateForPos(creature.getPosition()), creature.toCreatureView(), (short) walkTime.toMillis());
                        gameTasksScheduler.schedule(new GameTasksScheduler.Task(
                                walkTime,
                                () -> scheduleTakeNewPosition(creature.getId(), newPos, finalAction))
                        );
                    } else {
                        creature.finishWalk();
                        clientsNotificator.showFinishWalk(spectatorsCalculator.calculateForPos(creature.getPosition()), creature.toCreatureView());
                        if (IdsSequencer.isPlayerId(creature.getId())) {
                            clientsNotificator.showGameCommunicate("Cannot walk", creature.getId());
                        }

                        executeIfNonNull(finalAction);
                    }
                }, () -> {
                    // todo some communicate
                });
    }

    private void scheduleTakeNewPosition(short creatureId, Position newPos, Runnable finalAction) {
        gameState.getCreatureById(creatureId)
                .ifPresent(creature -> {
                    final var newField = gameState.getFieldByPosition(newPos);

                    if (newField.canWalkHere()) {
                        gameState.changeCreaturePos(creatureId, newPos);

                        if (creature.hasPlannedNextWalk()) {
                            startWalk(creature, finalAction);
                        } else {
                            creature.finishWalk();
                            clientsNotificator.showFinishWalk(spectatorsCalculator.calculateForPos(creature.getPosition()), creature.toCreatureView());
                            executeIfNonNull(finalAction);
                        }

                        fightManager.resumePossibleFights(creature);
                    } else {
                        creature.finishWalk();
                        clientsNotificator.showTakeOldPosition(spectatorsCalculator.calculateForPos(creature.getPosition()), creature.toCreatureView());
                        executeIfNonNull(finalAction);
                    }
                });
    }

    private boolean canWalkTo(Position position) {
        return gameState.getFieldByPosition(position)
                .canWalkHere();
    }

    private void executeIfNonNull(Runnable runnable) {
        if (Objects.nonNull(runnable)) {
            runnable.run();
        }
    }
}
