package pl.programowanieibiznes.mmorpgwebfluxserver.logic.log;

import java.util.Set;

public class LogHelper {

    private static final boolean ENABLE_LOGS = false;
    private static final short PLAYER_LOG_ID = 3;

    public static void log(String msg) {
        if(ENABLE_LOGS) {
            System.out.println(msg);
        }
    }

    public static void logForPlayer(Set<Short> playerIds, String msg) {
        if(playerIds.contains(PLAYER_LOG_ID)) {
            System.out.println(msg);
        }
    }
}
