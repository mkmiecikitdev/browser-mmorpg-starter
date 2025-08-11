package pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle;

public class BalanceFactors {
    // fight
    public static final double LOG_STATS_A = 25.97;
    public static final double LOG_STATS_B = 0.01;
    public static final double LOG_STATS_C = 0.99;

    public static final double ATTACKER_ADVANTAGE_FACTOR = 0;

    public static final double SIGMOID_HIT_CHANCE_FACTOR = 0.5;
    public static final double SIGMOID_WEAPON_DEFENCE_CHANCE_FACTOR = 0.5;
    public static final double SIGMOID_SHIELD_DEFENCE_CHANCE_FACTOR = 0.5;

    public static final double SCALED_LOGISTIC_CRITICAL_HIT_CHANCE_FACTOR = 0.02;

    public static final double STRENGTH_HIT_IMPACT = 3;
    public static final double MELEE_TECHNIQUE_IMPACT = 1;

    // others
    public static final int INIT_CAPACITY = 100;
    public static final int CAPACITY_PER_REAL_STRENGTH = 25;
    public static final double BASE_WALK_TIME_IN_MILLIS = 750;
    public static final double BASE_MELEE_ATTACK__IN_MILLIS = 100;

    public static final short HEALTH_INCREMENT_POINT = 25;

    public static final double EXP_DECAY_A = -0.05;
    public static final double EXP_DECAY_B = -1;
    public static final double EXP_DECAY_C = 0.1;

}
