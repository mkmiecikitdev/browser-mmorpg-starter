package pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.walk.WalkManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Direction;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.GameTasksScheduler;

import java.time.Duration;
import java.util.Random;

@RequiredArgsConstructor
public class FriendlyMonsterAIAction implements MonsterAIAction {

    private final WalkManager walkManager;
    private final GameTasksScheduler gameTasksScheduler;

    @Override
    public void accept(Monster monster, Runnable runnable) {
        walkManager.monsterWalk(monster.getId(), Direction.random(),
                () -> gameTasksScheduler.schedule(new GameTasksScheduler.Task(Duration.ofMillis(new Random().nextInt(500, 1000)), runnable)));
    }
}
