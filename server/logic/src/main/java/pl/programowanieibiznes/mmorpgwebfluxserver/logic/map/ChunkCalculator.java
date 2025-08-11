package pl.programowanieibiznes.mmorpgwebfluxserver.logic.map;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.player.Player;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.ChunkView;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.FieldView;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.InitData;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Vector;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@RequiredArgsConstructor
public class ChunkCalculator {

    private final GameState gameState;

    public InitData calculateInitData(Player player) {
        final var rows = MapConfig.LOADED_MAP_ROWS;
        final var cols = MapConfig.LOADED_MAP_COLS;

        final var currentPos = player.getPosition();

        final var mapPart = gameState.getPart(currentPos, MapConfig.LOADED_MAP_ROWS, MapConfig.LOADED_MAP_COLS);

        final var visibleMap = mapPart.asStream()
                .map(row -> Arrays.stream(row)
                        .map(Field::toVisibleObject)
                        .toArray(FieldView[]::new))
                .toArray(FieldView[][]::new);

        return new InitData(
                visibleMap,
                MapConfig.VISIBLE_ROWS,
                MapConfig.VISIBLE_COLUMNS,
                MapConfig.X_OFFSET_TO_REFRESH_MAP,
                MapConfig.Y_OFFSET_TO_REFRESH_MAP,
                mapPart.colStart(),
                mapPart.rowStart(),
                (short) 0,
                player.toCreatureView(),
                player.toPlayerStatsVisibleObject()
        );
    }

    public ChunkView calculateNewChunk(Position currentPos, Vector offset) {
        final var rows = MapConfig.LOADED_MAP_ROWS;
        final var cols = MapConfig.LOADED_MAP_COLS;

        final var visibleMap = new FieldView[rows][cols];
        final var rowStart = currentPos.y() - rows / 2;
        final var colStart = currentPos.x() - cols / 2;

        final var availableRows = availableRows(offset.dy(), rows);
        final var availableCols = availableCols(offset.dx(), cols);

        for (short i = 0; i < rows; i++) {
            for (short j = 0; j < cols; j++) {
                if (availableRows.contains(i) || availableCols.contains(j)) {
                    visibleMap[i][j] = gameState.getFieldByPosition(new Position(colStart + j, rowStart + i)).toVisibleObject();
                } else {
                    visibleMap[i][j] = null;
                }
            }
        }
        return new ChunkView(visibleMap, offset.dx(), offset.dy(), (short) 0);
    }

    private Set<Short> availableRows(byte offsetY, short rowsCount) {
        if (offsetY < 0) {
            return IntStream.range(0, Math.abs(offsetY))
                    .mapToObj(it -> (short) (it))
                    .collect(Collectors.toSet());
        } else if (offsetY > 0) {
            return IntStream.iterate(rowsCount - 1, i -> i > rowsCount - offsetY - 1, i -> i - 1)
                    .mapToObj(i -> (short) i)
                    .collect(Collectors.toSet());
        }

        return Set.of();
    }

    private Set<Short> availableCols(byte offsetX, short colsCount) {
        if (offsetX < 0) {
            return IntStream.range(0, Math.abs(offsetX))
                    .mapToObj(it -> (short) (it))
                    .collect(Collectors.toSet());
        } else if (offsetX > 0) {
            return IntStream.iterate(colsCount - 1, i -> i > colsCount - offsetX - 1, i -> i - 1)
                    .mapToObj(i -> (short) i)
                    .collect(Collectors.toSet());
        }

        return Set.of();
    }
}
