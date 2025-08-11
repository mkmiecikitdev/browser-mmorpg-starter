package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

public record InitData(
        FieldView[][] map,
        byte visibleRows,
        byte visibleCols,
        byte xOffsetToRefreshMap,
        byte yOffsetToRefreshMap,
        short startGlobalX,
        short startGlobalY,
        short startGlobalZ,
        CreatureView creatureView,
        PlayerStatsView playerStatsView
) {
}