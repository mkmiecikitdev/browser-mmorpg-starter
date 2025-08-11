package pl.programowanieibiznes.mmorpgwebfluxserver.logic;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.abilities.AbilityManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.actions.DoUseActionManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.battle.BattleManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.chat.Chat;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.dead.DeadManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.fight.FightManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.*;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster.*;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.moveitem.MoveItemManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.pathfinding.PathFinder;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.spawn.PlayerSpawnManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.walk.WalkManager;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class GameEntry implements Game {

    private final Chat chat;
    private final RefreshMapManager refreshMapManager;
    private final WalkManager walkManager;
    private final PlayerSpawnManager playerSpawnManager;
    private final DoUseActionManager doUseActionManager;
    private final MoveItemManager moveItemManager;
    private final AbilityManager abilityManager;

    public static GameEntry init(MapJSONField[] rawJSONMap, ClientsNotificator clientsNotificator, GameTasksScheduler gameTasksScheduler, IdsSequencer idsSequencer, GameStatePersister gameStatePersister) {
        final var gameState = new GameState(toMap(rawJSONMap), new HashMap<>(), new HashMap<>());

        final var chunkCalculator = new ChunkCalculator(gameState);
        final var spectatorsCalculator = new SpectatorsCalculator(gameState);
        final var gameStatePersisterJob = new GameStatePersisterJob(gameTasksScheduler, gameStatePersister, gameState);
        final var fightManager = new FightManager(
                gameState,
                spectatorsCalculator,
                clientsNotificator,
                gameTasksScheduler,
                new DeadManager(clientsNotificator, spectatorsCalculator, gameState, gameTasksScheduler, idsSequencer, gameStatePersisterJob),
                new BattleManager()
        );

        final var pathFinder = new PathFinder(gameState);
        final var walkManager = new WalkManager(gameState, clientsNotificator, gameTasksScheduler, spectatorsCalculator, fightManager, pathFinder);

        final var monsterAIActionProvider =  MonsterAIActionProvider.builder()
                .attackingMonsterAIAction(new AttackingMonsterAIAction(gameState, gameTasksScheduler, walkManager, fightManager, pathFinder))
                .friendlyMonsterAIAction(new FriendlyMonsterAIAction(walkManager, gameTasksScheduler))
                .build();

        Stream.of(rawJSONMap)
                .filter(it -> Objects.nonNull(it.monster()))
                .map(it -> MonsterSpawn.builder()
                        .position(new Position(it.position().x(), it.position().y()))
                        .baseSpawnTime(Duration.ofSeconds(it.monster().respawnTimeInSec()))
                        .prefabricate(MonsterPrefabricate.fromTypeId(it.monster().typeId()))
                        .spectatorsCalculator(spectatorsCalculator)
                        .gameState(gameState)
                        .gameTasksScheduler(gameTasksScheduler)
                        .clientsNotificator(clientsNotificator)
                        .idsSequencer(idsSequencer)
                        .monsterAIActionProvider(monsterAIActionProvider)
                        .build())
                .forEach(MonsterSpawn::scheduleSpawn);

        gameStatePersisterJob.run();

        return GameEntry.builder()
                .chat(new Chat(clientsNotificator, gameState))
                .walkManager(walkManager)
                .playerSpawnManager(new PlayerSpawnManager(gameState, clientsNotificator, chunkCalculator, spectatorsCalculator, gameStatePersister))
                .refreshMapManager(new RefreshMapManager(chunkCalculator, gameState, clientsNotificator))
                .doUseActionManager(new DoUseActionManager(gameState, fightManager, new CatDoctorManager(clientsNotificator, spectatorsCalculator)))
                .moveItemManager(new MoveItemManager(gameState, clientsNotificator, spectatorsCalculator))
                .abilityManager(new AbilityManager(gameState, clientsNotificator, spectatorsCalculator))
                .build();
    }

    @Override
    public void connectPlayer(PlayerSnapshot playerSnapshot, String username) {
        playerSpawnManager.spawnNewPlayer(playerSnapshot, username);
    }

    @Override
    public void disconnectPlayer(short executorId) {
        playerSpawnManager.removePlayer(executorId);
    }

    @Override
    public void sendMessage(short executorId, String message) {
        chat.send(executorId, message);
    }

    @Override
    public void startWalk(short executorId, Direction direction) {
        walkManager.playerWalk(executorId, direction);
    }

    @Override
    public void rotate(short executorId, Direction standDirection) {
        walkManager.rotate(executorId, standDirection);
    }

    @Override
    public void getPlayer(short executorId, short shortOtherPlayerId) {
        playerSpawnManager.showNewVisibleCreature(executorId, shortOtherPlayerId);
    }

    @Override
    public void refreshMap(short executorId, Vector offset) {
        refreshMapManager.showNewMapChunks(executorId, offset);
    }

    @Override
    public void doUseAction(short executorId, PositionView pos) {
        doUseActionManager.doAction(executorId, Position.of(pos));
    }

    @Override
    public void moveItem(short executorId, PositionView startPos, PositionView endPos) {
        moveItemManager.moveItem(executorId, Position.of(startPos), Position.of(endPos));
    }

    @Override
    public void increaseAbility(short executorId, AbilityType abilityType) {
        abilityManager.increase(executorId, abilityType);
    }

    @Override
    public void doLongWalkAction(short executorId, PositionView pos) {
        walkManager.playerLongWalk(executorId, Position.of(pos));
    }

    private static Map<Position, Field> toMap(MapJSONField[] rawJSONMap) {
        return Stream.of(rawJSONMap)
                .collect(Collectors.toMap(
                        it -> new Position(it.position().x(), it.position().y()),
                        Field::fromJSON
                ));
    }
}
