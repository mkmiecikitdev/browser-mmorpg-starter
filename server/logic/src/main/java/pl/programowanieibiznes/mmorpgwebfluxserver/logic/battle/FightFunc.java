package pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle;

import java.util.Random;

import static pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle.BalanceFactors.*;

public final class FightFunc {

    private FightFunc() {
    }

    private static final Random RANDOM = new Random();

    public static double randomFactor() {
        return x3fun(RANDOM.nextDouble());
    }

    public static double statsLogarithm(double x) {
        return LOG_STATS_A * Math.log(LOG_STATS_B * x + LOG_STATS_C) + 1;
    }

    public static double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-(x)));
    }

    public static double scaledLogistic(double x) {
        return (Math.exp(x) - 1) / (Math.exp(x) + 1);
    }

    private static double x3fun(double x) {
        return 8 * Math.pow(x - 0.5, 3) + 1;
    }

    public static double exponentialDecayFun(double x) {
        return Math.exp(EXP_DECAY_A * (x + EXP_DECAY_B)) + EXP_DECAY_C;
    }

    public static long expFun(short level) {
        double a = -0.083843;
        double b = 30.005097;
        double c = -165.434506;
        double d = 337.525485;
        double e = -202.012233;
        return 50 * Math.round((a * Math.pow(level, 4) + b * Math.pow(level, 3) + c * Math.pow(level, 2) + d * level + e) / 50);
    }

    public static void main(String[] args) {
        System.out.println(expFun((short) 1));
        System.out.println(expFun((short) 2));
        System.out.println(expFun((short) 3));
        System.out.println(expFun((short) 4));
        System.out.println(expFun((short) 5));
        System.out.println(expFun((short) 10));
        System.out.println(expFun((short) 50));
        System.out.println(expFun((short) 100));
        System.out.println(expFun((short) 200));

        System.out.println("---");
        System.out.println(FightFunc.statsLogarithm(1));
        System.out.println(FightFunc.statsLogarithm(10));
        System.out.println(FightFunc.statsLogarithm(100));
        System.out.println(FightFunc.statsLogarithm(500));
        System.out.println("---");
        System.out.println(FightFunc.exponentialDecayFun(FightFunc.statsLogarithm(1)));
        System.out.println(FightFunc.exponentialDecayFun(FightFunc.statsLogarithm(10)));
        System.out.println(FightFunc.exponentialDecayFun(FightFunc.statsLogarithm(50)));
        System.out.println(FightFunc.exponentialDecayFun(FightFunc.statsLogarithm(100)));
        System.out.println(FightFunc.exponentialDecayFun(FightFunc.statsLogarithm(500)));
    }
}
