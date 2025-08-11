package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

public interface SnapshotGenerator {

    PlayerSnapshot createPlayer(String username, PositionView position);

}
