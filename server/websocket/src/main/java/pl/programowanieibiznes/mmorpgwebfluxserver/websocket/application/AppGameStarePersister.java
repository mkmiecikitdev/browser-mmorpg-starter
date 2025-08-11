package pl.programowanieibiznes.mmorpgwebfluxserver.websocket.application;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.GameStatePersister;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PlayerSnapshot;

import java.util.List;

@RequiredArgsConstructor
public class AppGameStarePersister implements GameStatePersister {

    private final PlayerService playerService;

    @Override
    public void persistPlayer(PlayerSnapshot playerSnapshot) {
        playerService.persistPlayer(playerSnapshot)
                .subscribe();
    }

    @Override
    public void persistPlayers(List<PlayerSnapshot> playerSnapshots) {
        playerService.persistPlayers(playerSnapshots)
                .subscribe();
    }
}
