package pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.fight.FightManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.pathfinding.PathFinder;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.walk.WalkManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Direction;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.GameTasksScheduler;

import java.time.Duration;
import java.util.Random;

@RequiredArgsConstructor
public class AttackingMonsterAIAction implements MonsterAIAction {

    private final GameState gameState;
    private final GameTasksScheduler gameTasksScheduler;
    private final WalkManager walkManager;
    private final FightManager fightManager;
    private final PathFinder pathFinder;

    @Override
    public void accept(Monster monster, Runnable runnable) {
        if (monster.hasTarget()) {
            gameState.getCreatureById(monster.getTargetId())
                    .ifPresentOrElse(
                            target -> {
                                if (monster.getPosition().isNextTo(target.getPosition())) {
                                    if (monster.isReadyToAttack()) {
                                        this.fightManager.startAttack(monster, target);
                                    }

                                    gameTasksScheduler.schedule(new GameTasksScheduler.Task(Duration.ofMillis(200), runnable));
                                } else {
                                    pathFinder.findNextDirection(monster.getPosition(), target.getPosition())
                                            .ifPresentOrElse(
                                                    direction -> walkManager.monsterWalk(monster.getId(), direction, runnable),
                                                    () -> {
                                                        monster.clearTarget();
                                                        gameTasksScheduler.schedule(new GameTasksScheduler.Task(Duration.ofMillis(200), runnable));
                                                    }
                                            );
                                }
                            },
                            () -> {
                                monster.clearTarget();
                                gameTasksScheduler.schedule(new GameTasksScheduler.Task(Duration.ofMillis(200), runnable));
                            }
                    );
        } else {
            pathFinder.findNearestPlayer(monster.getPosition())
                    .ifPresentOrElse(target -> {
                                fightManager.setNewTarget(monster, target);
                                runnable.run();
                            },
                            () -> walkManager.monsterWalk(monster.getId(), Direction.random(),
                                    () -> gameTasksScheduler.schedule(new GameTasksScheduler.Task(Duration.ofMillis(new Random().nextInt(500, 1000)), runnable)))
                    );

        }
    }
}
