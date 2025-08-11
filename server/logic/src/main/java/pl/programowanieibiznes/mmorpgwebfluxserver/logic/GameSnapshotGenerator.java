package pl.programowanieibiznes.mmorpgwebfluxserver.logic;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.player.Player;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.IdsSequencer;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PlayerSnapshot;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PositionView;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.SnapshotGenerator;

@RequiredArgsConstructor
public class GameSnapshotGenerator implements SnapshotGenerator {

    private final IdsSequencer idsSequencer;

    @Override
    public PlayerSnapshot createPlayer(String username, PositionView positionView) {
        return new Player(idsSequencer.nextPlayerId(), username, Position.of(positionView))
                .toSnapshot();
    }
}
