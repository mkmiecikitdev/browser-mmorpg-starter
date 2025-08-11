package pl.programowanieibiznes.mmorpgwebfluxserver.logic.spawn;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.ChunkCalculator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.SpectatorsCalculator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.player.Player;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ClientsNotificator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.GameStatePersister;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PlayerSnapshot;

@RequiredArgsConstructor
public class PlayerSpawnManager {

    private final GameState gameState;
    private final ClientsNotificator clientsNotificator;
    private final ChunkCalculator chunkCalculator;
    private final SpectatorsCalculator spectatorsCalculator;
    private final GameStatePersister gameStatePersister;

    public void spawnNewPlayer(PlayerSnapshot playerSnapshot, String username) {
        final Player player = new Player(playerSnapshot, username);
        gameState.addPlayer(player);
        clientsNotificator.showInitData(chunkCalculator.calculateInitData(player));
        clientsNotificator.showNewCreatureSpawned(spectatorsCalculator.calculateWithoutCurrentPlayer(player), player.toCreatureView());
        clientsNotificator.showOnlinePlayersToAll(gameState.getPlayersOnline());
    }

    public void removePlayer(short playerId) {
        gameState.removePlayer(playerId)
                .ifPresent(removedPlayer -> {
                    clientsNotificator.showPlayerRemoved(spectatorsCalculator.calculateWithoutCurrentPlayer(removedPlayer), removedPlayer.getId());
                    clientsNotificator.showOnlinePlayersToAll(gameState.getPlayersOnline());
                    gameStatePersister.persistPlayer(removedPlayer.toSnapshot());
                });
    }

    public void showNewVisibleCreature(short executorId, short otherCreatureId) {
        gameState.getCreatureById(otherCreatureId)
                .ifPresent(it -> clientsNotificator.showNewVisibleCreature(executorId, it.toCreatureView()));
    }
}
