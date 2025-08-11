package pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle;

public record AttackResult(AttackResultType type, short hitPoints) {

    public static AttackResult missed() {
        return new AttackResult(AttackResultType.MISS, (short) 0);
    }

    public static AttackResult parried(short hitPoints) {
        return new AttackResult(AttackResultType.PARRIED, hitPoints);
    }

    public static AttackResult blocked(short hitPoints) {
        return new AttackResult(AttackResultType.BLOCKED, hitPoints);
    }

    public static AttackResult hit(short hitPoints) {
        return new AttackResult(AttackResultType.HIT, hitPoints);
    }

    public static AttackResult hitZero() {
        return hit((short) 0);
    }

    public static AttackResult criticHit(short hitPoints) {
        return new AttackResult(AttackResultType.CRITIC_HIT, hitPoints);
    }

    public static AttackResult criticHitZero() {
        return criticHit((short) 0);
    }
}
