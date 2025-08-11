package pl.programowanieibiznes.mmorpgwebfluxserver.websocket;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.*;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.CommandSerializer;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors.InitDataProcessor;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.serializers.processors.LoadNewChunksProcessor;

import java.util.Map;
import java.util.Set;

@RequiredArgsConstructor
public class WebfluxClientsNotificator implements ClientsNotificator {

    private final Map<Direction, Byte> ROTATE_CLIENT_COMMANDS_MAP = Map.of(
            Direction.LEFT, ClientCommandTypes.SHOW_ROTATE_LEFT,
            Direction.UP, ClientCommandTypes.SHOW_ROTATE_UP,
            Direction.RIGHT, ClientCommandTypes.SHOW_ROTATE_RIGHT,
            Direction.DOWN, ClientCommandTypes.SHOW_ROTATE_DOWN
    );

    private final Map<Direction, Byte> START_WALK_CLIENT_COMMANDS_MAP = Map.of(
            Direction.LEFT, ClientCommandTypes.SHOW_START_WALK_LEFT,
            Direction.UP, ClientCommandTypes.SHOW_START_WALK_UP,
            Direction.RIGHT, ClientCommandTypes.SHOW_START_WALK_RIGHT,
            Direction.DOWN, ClientCommandTypes.SHOW_START_WALK_DOWN
    );

    private final Map<AbilityType, Byte> ABILITY_TYPE_CLIENT_COMMANDS_MAP = Map.of(
            AbilityType.STRENGTH, ClientCommandTypes.SHOW_UPGRADED_STRENGTH,
            AbilityType.HEALTH, ClientCommandTypes.SHOW_UPGRADED_HEALTH,
            AbilityType.MELEE_ATTACK_SPEED, ClientCommandTypes.SHOW_UPGRADED_MELEE_ATTACK_SPEED,
            AbilityType.MELEE_TECHNIQUE, ClientCommandTypes.SHOW_UPGRADED_MELEE_TECHNIQUE,
            AbilityType.PRECISION, ClientCommandTypes.SHOW_UPGRADED_PRECISION,
            AbilityType.REFLEX, ClientCommandTypes.SHOW_UPGRADED_REFLEX,
            AbilityType.WALKING_SPEED, ClientCommandTypes.SHOW_UPGRADED_WALKING_SPEED,
            AbilityType.SHIELD_TECHNIQUE, ClientCommandTypes.SHOW_UPGRADED_SHIELD_TECHNIQUE
    );

    private final SessionManager sessionManager;

    @Override
    public void showMessageToAll(short executorId, String message) {
        sessionManager.broadcastMessageToAll(() -> new CommandSerializer(ClientCommandTypes.SHOW_MESSAGE)
                .writeShort(executorId)
                .writeLongText(message)
                .serialize());
    }

    @Override
    public void showGameCommunicate(String message, short receiverId) {
        sessionManager.broadcastMessageToAll(() -> new CommandSerializer(ClientCommandTypes.SHOW_GAME_COMMUNICATE)
                .writeLongText(message)
                .serialize());
    }

    @Override
    public void showOnlinePlayersToAll(short playersAmount) {
        sessionManager.broadcastMessageToAll(() -> new CommandSerializer(ClientCommandTypes.SHOW_ONLINE_PLAYERS)
                .writeShort(playersAmount)
                .serialize());
    }

    @Override
    public void showInitData(InitData initData) {
        sessionManager.sendMessageToUser(initData.creatureView().id(), () -> new CommandSerializer(ClientCommandTypes.SHOW_MAP)
                .writeCustom(new InitDataProcessor(initData))
                .serialize()
        );
    }

    @Override
    public void showNewMapChunks(ChunkView newMapChunks, short receiverId) {
        sessionManager.sendMessageToUser(receiverId, () -> new CommandSerializer(ClientCommandTypes.SHOW_NEW_CHUNK)
                .writeCustom(new LoadNewChunksProcessor(receiverId, newMapChunks))
                .serialize()
        );
    }

    @Override
    public void showStartWalk(Set<Short> spectators, CreatureView creatureView, short walkTimeInMillis) {
        sessionManager.broadcastMessage(spectators, () -> new CommandSerializer(START_WALK_CLIENT_COMMANDS_MAP.get(creatureView.walkDirection()))
                .writeShort(creatureView.id())
                .writeShort(walkTimeInMillis)
                .writePosition(creatureView.position())
                .serialize()
        );
    }

    @Override
    public void showFinishWalk(Set<Short> spectators, CreatureView creatureView) {
        sessionManager.broadcastMessage(spectators, () -> new CommandSerializer(ClientCommandTypes.SHOW_FINISH_WALK)
                .writeShort(creatureView.id())
                .writeStandDirection(creatureView.standDirection())
                .writePosition(creatureView.position())
                .serialize()
        );
    }

    @Override
    public void showTakeOldPosition(Set<Short> spectators, CreatureView creatureView) {
        sessionManager.broadcastMessage(spectators, () -> new CommandSerializer(ClientCommandTypes.SHOW_TAKE_OLD_POSITION)
                .writeShort(creatureView.id())
                .writePosition(creatureView.position())
                .serialize()
        );
    }

    @Override
    public void showRotate(Set<Short> spectators, CreatureView creatureView) {
        sessionManager.broadcastMessage(spectators, () -> new CommandSerializer(ROTATE_CLIENT_COMMANDS_MAP.get(creatureView.standDirection()))
                .writeShort(creatureView.id())
                .serialize());
    }

    @Override
    public void showNewCreatureSpawned(Set<Short> spectators, CreatureView creatureView) {
        sessionManager.broadcastMessage(spectators, () -> new CommandSerializer(ClientCommandTypes.SHOW_SPAWN_NEW_PLAYER)
                .writePosition(creatureView.position())
                .writeCharacter(creatureView)
                .serialize()
        );
    }

    @Override
    public void showPlayerRemoved(Set<Short> spectators, short playerId) {
        sessionManager.broadcastMessage(spectators, () -> new CommandSerializer(ClientCommandTypes.SHOW_REMOVE_PLAYER)
                .writeShort(playerId)
                .serialize()
        );
    }

    @Override
    public void showNewVisibleCreature(short receiverId, CreatureView creatureView) {
        sessionManager.sendMessageToUser(receiverId, () -> new CommandSerializer(ClientCommandTypes.SHOW_NEW_VISIBLE_PLAYER)
                .writePosition(creatureView.position())
                .writeCharacter(creatureView)
                .serialize()
        );
    }

    @Override
    public void showTargetLoss(short receiverId) {
        sessionManager.sendMessageToUser(receiverId, () -> new CommandSerializer(ClientCommandTypes.SHOW_TARGET_LOSS)
                .serialize()
        );
    }

    @Override
    public void showClearTarget(short receiverId) {
        sessionManager.sendMessageToUser(receiverId, () -> new CommandSerializer(ClientCommandTypes.SHOW_CLEAR_TARGET)
                .serialize()
        );
    }

    @Override
    public void showNewTarget(short receiverId, short targetId) {
        sessionManager.sendMessageToUser(receiverId, () -> new CommandSerializer(ClientCommandTypes.SHOW_NEW_TARGET)
                .writeShort(targetId)
                .serialize()
        );
    }

    @Override
    public void showCreatureDead(Set<Short> spectators, short deadPlayerId, ItemView itemView) {
        sessionManager.broadcastMessage(spectators, () -> new CommandSerializer(ClientCommandTypes.SHOW_PLAYER_DEAD)
                .writeShort(deadPlayerId)
                .writePosition(itemView.positionView())
                .writeItem(itemView)
                .serialize()
        );
    }

    @Override
    public void removeItem(Set<Short> spectators, short itemId) {
        sessionManager.broadcastMessage(spectators, () -> new CommandSerializer(ClientCommandTypes.SHOW_REMOVE_ITEM)
                .writeShort(itemId)
                .serialize()
        );
    }

    @Override
    public void addItem(Set<Short> spectators, ItemView itemView) {
        sessionManager.broadcastMessage(spectators, () -> new CommandSerializer(ClientCommandTypes.SHOW_ADD_ITEM)
                .writePosition(itemView.positionView())
                .writeItem(itemView)
                .serialize()
        );
    }

    @Override
    public void showNewExp(Set<Short> spectators, short attackerId, long gainedExp, ExpView expView) {
        sessionManager.broadcastMessage(spectators, () -> new CommandSerializer(ClientCommandTypes.SHOW_NEW_EXP)
                .writeShort(attackerId)
                .writeLong(gainedExp)
                .writeExp(expView)
                .serialize()
        );
    }

    @Override
    public void showUpgradedAbility(short receiverId, AbilityType abilityType, short abilityValue, short abilityPoints) {
        sessionManager.sendMessageToUser(receiverId, () -> new CommandSerializer(ABILITY_TYPE_CLIENT_COMMANDS_MAP.get(abilityType))
                .writeShort(abilityValue)
                .writeShort(abilityPoints)
                .serialize()
        );
    }

    @Override
    public void showNewHealth(Set<Short> spectators, short playerId, short currentHealth, short fullHealth, short difference) {
        sessionManager.broadcastMessage(spectators, () -> new CommandSerializer(ClientCommandTypes.SHOW_NEW_HEALTH)
                .writeShort(playerId)
                .writeShort(currentHealth)
                .writeShort(fullHealth)
                .writeShort(difference)
                .serialize()
        );
    }

    @Override
    public void showNewCapacity(short receiverId, PlayerStatsView playerStatsView) {
        sessionManager.sendMessageToUser(receiverId, () -> new CommandSerializer(ClientCommandTypes.SHOW_NEW_CAPACITY)
                .writeShort(playerStatsView.capacity())
                .writeByte(playerStatsView.loadPercent())
                .serialize()
        );
    }

    @Override
    public void showSound(Set<Short> spectators, short creatureId, String sound) {
        sessionManager.broadcastMessage(spectators, () -> new CommandSerializer(ClientCommandTypes.SHOW_SOUND)
                .writeShort(creatureId)
                .writeShortText(sound)
                .serialize()
        );
    }
}
