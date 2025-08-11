package pl.programowanieibiznes.mmorpgwebfluxserver.logic.fight;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public record Fight(Short targetId, LocalDateTime lastHitTime,
                    boolean isWaitingFotNextHit) {

    public Fight() {
        this(null, LocalDateTime.now(), false);
    }

    public boolean canAttack(Duration attackCooldownTime) {
        return Duration.between(lastHitTime, LocalDateTime.now()).compareTo(attackCooldownTime) > 0;
    }

    public Duration calculateTimeLeftToHit(Duration attackCooldownTime) {
        return attackCooldownTime.minus(Duration.between(lastHitTime, LocalDateTime.now()));
    }

    public boolean hasTarget() {
        return Objects.nonNull(targetId);
    }

    public Fight setNewTarget(short targetId) {
        return new Fight(targetId, lastHitTime, isWaitingFotNextHit);
    }

    public Fight clearTarget() {
        return new Fight(null, lastHitTime, false);
    }

    public Fight doHit() {
        return new Fight(targetId, LocalDateTime.now(), true);
    }

    public Fight finishWaitForNextHit() {
        return new Fight(targetId, lastHitTime, false);
    }
}
