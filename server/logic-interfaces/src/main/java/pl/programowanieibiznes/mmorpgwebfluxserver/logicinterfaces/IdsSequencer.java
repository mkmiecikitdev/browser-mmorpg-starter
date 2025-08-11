package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

public interface IdsSequencer {

    short MAX_PLAYER_ID = 500;

    short nextPlayerId();

    short nextMonsterId();

    short nextItemId();

    Snapshot getSnapshot();

    static boolean isPlayerId(short id) {
        return id <= MAX_PLAYER_ID;
    }

    record Snapshot(short playerIdSequence, short itemIdSequence) {
    }
}
