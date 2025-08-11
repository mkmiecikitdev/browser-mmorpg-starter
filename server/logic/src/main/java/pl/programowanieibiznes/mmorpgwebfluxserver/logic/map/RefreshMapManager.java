package pl.programowanieibiznes.mmorpgwebfluxserver.logic.map;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ClientsNotificator;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Vector;

@RequiredArgsConstructor
public class RefreshMapManager {

    private final ChunkCalculator chunkCalculator;
    private final GameState gameState;
    private final ClientsNotificator clientsNotificator;


    public void showNewMapChunks(short executorId, Vector offset) {
        gameState.getPlayerById(executorId)
                .ifPresent(currentPlayer -> clientsNotificator.showNewMapChunks(chunkCalculator.calculateNewChunk(currentPlayer.getPosition(), offset), executorId));
    }
}
