package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

public record Vector(byte dx, byte dy, byte dz) {

    public short dxAbs() {
        return (short) Math.abs(dx);
    }

    public short dyAbs() {
        return (short) Math.abs(dy);
    }

    public short dzAbs() {
        return (short) Math.abs(dz);
    }

    public boolean isNotZero() {
        return dxAbs() != 0 || dyAbs() != 0 || dzAbs() != 0;
    }
}
