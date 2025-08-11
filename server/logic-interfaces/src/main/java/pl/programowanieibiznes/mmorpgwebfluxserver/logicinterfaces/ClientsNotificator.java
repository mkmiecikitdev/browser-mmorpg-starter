package pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces;

import java.util.Set;

public interface ClientsNotificator {

    void showMessageToAll(short executorId, String message);

    void showGameCommunicate(String message, short receiverId);

    void showOnlinePlayersToAll(short playersAmount);

    void showInitData(InitData initData);

    void showNewMapChunks(ChunkView newMapChunks, short receiverId);

    void showStartWalk(Set<Short> spectators, CreatureView creatureView, short walkTimeInMillis);

    void showFinishWalk(Set<Short> spectators, CreatureView creatureView);

    void showTakeOldPosition(Set<Short> spectators, CreatureView creatureView);

    void showRotate(Set<Short> spectators, CreatureView creatureView);

    void showNewCreatureSpawned(Set<Short> spectators, CreatureView creatureView);

    void showPlayerRemoved(Set<Short> spectators, short playerId);

    void showNewVisibleCreature(short receiverId, CreatureView creatureView);

    void showTargetLoss(short receiverId);

    void showClearTarget(short receiverId);

    void showNewTarget(short receiverId, short targetId);

    void showCreatureDead(Set<Short> spectators, short deadPlayerId, ItemView itemView);

    void removeItem(Set<Short> spectators, short itemId);

    void addItem(Set<Short> spectators, ItemView itemView);

    void showNewExp(Set<Short> spectators, short attackerId, long gainedExp, ExpView expView);

    void showUpgradedAbility(short receiverId, AbilityType abilityType, short abilityValue, short abilityPoints);

    void showNewHealth(Set<Short> spectators, short playerId, short currentHealth, short fullHealth, short difference);

    void showNewCapacity(short receiverId, PlayerStatsView playerStatsView);

    void showSound(Set<Short> spectators, short creatureId, String sound);
}
