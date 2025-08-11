package pl.programowanieibiznes.mmorpgwebfluxserver.logic.dead;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.GameStatePersisterJob;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature.Creature;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.items.Corpse;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.SpectatorsCalculator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ClientsNotificator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.GameTasksScheduler;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.IdsSequencer;

import java.time.Duration;

@RequiredArgsConstructor
public class DeadManager {

    private final ClientsNotificator clientsNotificator;
    private final SpectatorsCalculator spectatorsCalculator;
    private final GameState gameState;
    private final GameTasksScheduler gameTasksScheduler;
    private final IdsSequencer idsSequencer;
    private final GameStatePersisterJob gameStatePersisterJob;

    public void deadCreature(Creature attacker, Creature killed) {
        final var field = gameState.getFieldByPosition(killed.getPosition());
        final var corpse = field.deadCreature(killed.getId(), idsSequencer);
        killed.executeAfterDeadActions();

        if (IdsSequencer.isPlayerId(killed.getId())) {
            gameStatePersisterJob.persistPlayerById(killed.getId());
        }

        gameState.removeCreature(killed.getId());

        attacker.executeAfterKillActions(killed);

        gameTasksScheduler.schedule(new GameTasksScheduler.Task(
                Duration.ofMillis(200),
                () -> scheduleNotify(attacker.getId(), killed.getId(), killed.getPosition(), killed.getExpForKill(), corpse)
        ));
    }

    private void scheduleNotify(short attackerId, short killedId, Position killedPos, long gainedExp, Corpse corpse) {
        final var spectatorsIds = spectatorsCalculator.calculateForPos(killedPos);

        if (IdsSequencer.isPlayerId(killedId)) {
            spectatorsIds.add(killedId);
        }

        clientsNotificator.showCreatureDead(spectatorsIds, killedId, corpse.toVisibleObject());

        gameState.getPlayerById(attackerId)
                .ifPresent(playerAttacker ->
                        clientsNotificator.showNewExp(spectatorsIds, attackerId, gainedExp, playerAttacker.toExpViewVisibleObject()));
    }
}
