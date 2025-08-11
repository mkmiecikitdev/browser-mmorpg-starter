package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

import java.util.Random;

public enum Direction {

    LEFT, UP, RIGHT, DOWN;

    public static Direction random() {
        return switch (new Random().nextInt(4)) {
            case 0 -> Direction.LEFT;
            case 1 -> Direction.UP;
            case 2 -> Direction.RIGHT;
            default -> Direction.DOWN;
        };
    }
}
