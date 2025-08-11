package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

import java.util.List;

public interface GameStatePersister {

    void persistPlayer(PlayerSnapshot playerSnapshot);

    void persistPlayers(List<PlayerSnapshot> playerSnapshots);

}
