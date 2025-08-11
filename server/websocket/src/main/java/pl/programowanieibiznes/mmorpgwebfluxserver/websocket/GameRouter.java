package pl.programowanieibiznes.mmorpgwebfluxserver.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBuffer;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Direction;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Game;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.AbilityType;
import pl.programowanieibiznes.mmorpgwebfluxserver.websocket.deserializers.*;

@Slf4j
@RequiredArgsConstructor
public class GameRouter {

    private final TextDeserializer textDeserializer;
    private final VectorDeserializer vectorDeserializer;
    private final PlayerIdDeserializer playerIdDeserializer;
    private final DoActionDeserializer doActionDeserializer;
    private final MoveItemDeserializer moveItemDeserializer;
    private final Game game;

    public Runnable route(DataBuffer dataBuffer, short executorId) {
        return switch (dataBuffer.read()) {
            case ServerCommandTypes.SEND_MESSAGE -> textDeserializer.deserialize(dataBuffer)
                    .map(it -> (Runnable) () -> game.sendMessage(executorId, it))
                    .orElseGet(() -> () -> {
                        // empty runnable
                    });
            case ServerCommandTypes.WALK_LEFT -> () -> game.startWalk(executorId, Direction.LEFT);
            case ServerCommandTypes.WALK_UP -> () -> game.startWalk(executorId, Direction.UP);
            case ServerCommandTypes.WALK_RIGHT -> () -> game.startWalk(executorId, Direction.RIGHT);
            case ServerCommandTypes.WALK_DOWN -> () -> game.startWalk(executorId, Direction.DOWN);
            case ServerCommandTypes.ROTATE_LEFT -> () -> game.rotate(executorId, Direction.LEFT);
            case ServerCommandTypes.ROTATE_UP -> () -> game.rotate(executorId, Direction.UP);
            case ServerCommandTypes.ROTATE_RIGHT -> () -> game.rotate(executorId, Direction.RIGHT);
            case ServerCommandTypes.ROTATE_DOWN -> () -> game.rotate(executorId, Direction.DOWN);
            case ServerCommandTypes.REFRESH_MAP -> {
                final var vector = vectorDeserializer.deserialize(dataBuffer);
                yield () -> game.refreshMap(executorId, vector);
            }
            case ServerCommandTypes.GET_PLAYER -> {
                final var otherPlayerId = playerIdDeserializer.deserialize(dataBuffer);
                yield () -> game.getPlayer(executorId, otherPlayerId);
            }
            case ServerCommandTypes.DO_USE_ACTION -> {
                final var pos = doActionDeserializer.deserialize(dataBuffer);
                yield () -> game.doUseAction(executorId, pos);
            }
            case ServerCommandTypes.MOVE_ITEM -> {
                final var moveItemInputData = moveItemDeserializer.deserialize(dataBuffer);
                yield () -> game.moveItem(executorId, moveItemInputData.startPos(), moveItemInputData.endPos());
            }
            case ServerCommandTypes.INCREASE_HEALTH -> () -> game.increaseAbility(executorId, AbilityType.HEALTH);
            case ServerCommandTypes.INCREASE_PRECISION -> () -> game.increaseAbility(executorId, AbilityType.PRECISION);
            case ServerCommandTypes.INCREASE_REFLEX -> () -> game.increaseAbility(executorId, AbilityType.REFLEX);
            case ServerCommandTypes.INCREASE_STRENGTH -> () -> game.increaseAbility(executorId, AbilityType.STRENGTH);
            case ServerCommandTypes.INCREASE_MELEE_ATTACK_SPEED ->
                    () -> game.increaseAbility(executorId, AbilityType.MELEE_ATTACK_SPEED);
            case ServerCommandTypes.INCREASE_WALKING_SPEED ->
                    () -> game.increaseAbility(executorId, AbilityType.WALKING_SPEED);
            case ServerCommandTypes.INCREASE_MELEE_TECHNIQUE ->
                    () -> game.increaseAbility(executorId, AbilityType.MELEE_TECHNIQUE);
            case ServerCommandTypes.INCREASE_SHIELD_TECHNIQUE ->
                    () -> game.increaseAbility(executorId, AbilityType.SHIELD_TECHNIQUE);
            case ServerCommandTypes.DO_LONG_WALK_ACTION -> {
                final var pos = doActionDeserializer.deserialize(dataBuffer);
                yield () -> game.doLongWalkAction(executorId, pos);
            }

            default -> () -> log.error("Unknown command");
        };
    }
}
