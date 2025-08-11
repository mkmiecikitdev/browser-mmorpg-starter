package pl.programowanieibiznes.mmorpgwebfluxserver.logic.map;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.player.Player;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@RequiredArgsConstructor
public class SpectatorsCalculator {

    private final GameState gameState;

    public Set<Short> calculateWithoutCurrentPlayer(Player player) {
        final var spectators = calculateForPos(player.getPosition());
        spectators.remove(player.getId());
        return spectators;
    }

    public Set<Short> calculateForPos(Position currentPos) {
        final Set<Short> spectators = new HashSet<>();

        gameState.getPart(currentPos, MapConfig.ROWS_OF_VISIBLE_SPECTATORS, MapConfig.COLS_OF_VISIBLE_SPECTATORS)
                .asMap()
                .values()
                .forEach(it -> {
                    if(Objects.nonNull(it)) {
                        spectators.addAll(it.getSpectatorsIds());
                    }
                });

        return spectators;
    }
}
