package pl.programowanieibiznes.mmorpgwebfluxserver.logic.helpers;


import java.util.Random;

public class RandomNumberGenerator {
    public static short nextShort(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("Max must be greater than min");
        }

        final var random = new Random();
        return (short) (random.nextInt((max - min) + 1) + min);
    }
}