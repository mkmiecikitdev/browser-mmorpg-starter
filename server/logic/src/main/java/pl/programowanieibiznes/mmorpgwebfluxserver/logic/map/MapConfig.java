package pl.programowanieibiznes.mmorpgwebfluxserver.logic.map;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class MapConfig {

    public static final byte VISIBLE_ROWS = 13;
    public static final byte VISIBLE_COLUMNS = 17;

    private static final byte VISIBLE_BUFFER_FACTOR = 3;
    public static final byte LOADED_MAP_ROWS = VISIBLE_ROWS * VISIBLE_BUFFER_FACTOR;
    public static final byte LOADED_MAP_COLS = VISIBLE_COLUMNS * VISIBLE_BUFFER_FACTOR;

    public static final byte ROWS_OF_VISIBLE_SPECTATORS = VISIBLE_ROWS * 4;
    public static final byte COLS_OF_VISIBLE_SPECTATORS = VISIBLE_COLUMNS * 4;

    public static final byte X_OFFSET_TO_REFRESH_MAP = (VISIBLE_COLUMNS + 1) / 2;
    public static final byte Y_OFFSET_TO_REFRESH_MAP = (VISIBLE_ROWS + 1) / 2;

    public static final byte VISIBLE_DISTANCE_X = X_OFFSET_TO_REFRESH_MAP;
    public static final byte VISIBLE_DISTANCE_Y = Y_OFFSET_TO_REFRESH_MAP;

    public static final byte ROWS_OF_MONSTER_VISION = VISIBLE_ROWS + 2;
    public static final byte COLS_OF_MONSTER_VISION = VISIBLE_COLUMNS + 2;

}