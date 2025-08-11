package pl.programowanieibiznes.mmorpgwebfluxserver.logic;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.player.Player;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.GameStatePersister;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.GameTasksScheduler;

import java.time.Duration;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class GameStatePersisterJob {

    private final GameTasksScheduler gameTasksScheduler;
    private final GameStatePersister gameStatePersister;
    private final GameState gameState;


    public void run() {
        schedule();
    }

    public void persistPlayerById(short playerId) {
        gameState.getPlayerById(playerId)
                .ifPresent(it -> gameStatePersister.persistPlayer(it.toSnapshot()));
    }

    private void schedule() {
        gameTasksScheduler.schedule(new GameTasksScheduler.Task(Duration.ofSeconds(10), this::saveActivePlayers));
    }

    private void saveActivePlayers() {
        schedule();
        gameStatePersister.persistPlayers(gameState.getAllPlayers()
                .stream()
                .map(Player::toSnapshot)
                .collect(Collectors.toList()));
    }
}
