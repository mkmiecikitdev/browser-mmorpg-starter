package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

public interface Game {

    void connectPlayer(PlayerSnapshot playerSnapshot, String username);

    void disconnectPlayer(short executorId);

    void refreshMap(short executorId, Vector offset);

    void sendMessage(short executorId, String message);

    void startWalk(short executorId, Direction direction);

    void rotate(short executorId, Direction direction);

    void getPlayer(short executorId, short otherPlayerId);

    void doUseAction(short executorId, PositionView pos);

    void moveItem(short executorId, PositionView startPos, PositionView endPos);

    void increaseAbility(short executorId, AbilityType abilityType);

    void doLongWalkAction(short executorId, PositionView pos);
}
