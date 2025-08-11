package pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster;

import lombok.Builder;
import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.SpectatorsCalculator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ClientsNotificator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.GameTasksScheduler;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.IdsSequencer;

import java.time.Duration;

@RequiredArgsConstructor
@Builder
public class MonsterSpawn {

    private final MonsterPrefabricate prefabricate;
    private final Duration baseSpawnTime;
    private final Position position;
    private final GameTasksScheduler gameTasksScheduler;
    private final GameState gameState;
    private final ClientsNotificator clientsNotificator;
    private final SpectatorsCalculator spectatorsCalculator;
    private final IdsSequencer idsSequencer;
    private final MonsterAIActionProvider monsterAIActionProvider;

    public void scheduleSpawn() {
        gameTasksScheduler.schedule(new GameTasksScheduler.Task(baseSpawnTime, this::spawn));
    }

    private void spawn() {
        final var newMonster = new Monster(
                idsSequencer.nextMonsterId(),
                prefabricate.getTypeId(),
                prefabricate.getMonsterName(),
                position,
                prefabricate.getAbilities(),
                this,
                prefabricate.getMonsterBehaviorType());

        gameState.addMonster(newMonster);
        clientsNotificator.showNewCreatureSpawned(spectatorsCalculator.calculateForPos(position), newMonster.toCreatureView());

        gameTasksScheduler.schedule(new GameTasksScheduler.Task(Duration.ofSeconds(1), () -> new MonsterAI(gameState, monsterAIActionProvider, newMonster.getId()).run()));
    }
}
