package pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature;

public record CurrentHealth(short value) {

    public CurrentHealth minus(short dHp) {
        final var newHp = value - dHp;
        if (newHp < 0) {
            return new CurrentHealth((byte) 0);
        }

        return new CurrentHealth((short) newHp);
    }

    public CurrentHealth add(short dHp) {
        return new CurrentHealth((short) (value + dHp));
    }

    public boolean isZero() {
        return value == 0;
    }
}