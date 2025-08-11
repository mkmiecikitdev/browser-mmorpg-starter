package pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature.Creature;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Field;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster.Monster;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.player.Player;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.IdsSequencer;

import java.util.*;

@RequiredArgsConstructor
public class GameState {

    private final Map<Position, Field> gameMap;
    private final Map<Short, Player> players;
    private final Map<Short, Monster> monsters;

    public void addPlayer(Player player) {
        players.put(player.getId(), player);
        gameMap.get(player.getPosition()).placePlayer(player);
    }

    public void addMonster(Monster monster) {
        monsters.put(monster.getId(), monster);
        gameMap.get(monster.getPosition()).placeMonster(monster);
    }

    public Optional<Player> removePlayer(short playerId) {
        return Optional.ofNullable(players.remove(playerId))
                .map(it -> {
                    gameMap.get(it.getPosition()).removePlayer(playerId);
                    return it;
                });
    }

    public Optional<? extends Creature> removeCreature(short creatureId) {
        if (IdsSequencer.isPlayerId(creatureId)) {
            return removePlayer(creatureId);
        }

        return removeMonster(creatureId);
    }

    public void changeCreaturePos(short creatureId, Position newPos) {
        if (IdsSequencer.isPlayerId(creatureId)) {
            getPlayerById(creatureId)
                    .ifPresent(player -> {
                        gameMap.get(player.getPosition()).removePlayer(creatureId);
                        player.updatePosition(newPos);
                        gameMap.get(player.getPosition()).placePlayer(player);
                    });
        } else {
            getMonsterById(creatureId)
                    .ifPresent(monster -> {
                        gameMap.get(monster.getPosition()).removeMonster(creatureId);
                        monster.updatePosition(newPos);
                        gameMap.get(monster.getPosition()).placeMonster(monster);
                    });
        }
    }

    public Field getFieldByPosition(Position position) {
        return gameMap.get(position);
    }

    public Optional<Player> getPlayerById(short playerId) {
        return Optional.ofNullable(players.get(playerId));
    }

    public Optional<Monster> getMonsterById(short monsterId) {
        return Optional.ofNullable(monsters.get(monsterId));
    }

    public Optional<Creature> getCreatureById(short creatureId) {
        return getPlayerById(creatureId)
                .map(it -> (Creature) it)
                .or(() -> getMonsterById(creatureId));
    }

    public Set<Creature> getCreaturesByPosition(Position position) {
        return getFieldByPosition(position).getAllCreatures();
    }

    public short getPlayersOnline() {
        return (short) players.size();
    }

    public Collection<Player> getAllPlayers() {
        return players.values();
    }

    public Map<Position, Field> getMap() {
        return this.gameMap;
    }

    public MapPart getPart(Position center, short rows, short cols) {
        short rowStart = (short) (center.y() - rows / 2);
        short colStart = (short) (center.x() - cols / 2);

        final Map<Position, Field> asMap = new HashMap<>();
        final Field[][] asMatrix = new Field[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                final var pos = new Position(colStart + j, rowStart + i);
                final var field = getFieldByPosition(pos);
                asMap.put(pos, field);
                asMatrix[i][j] = field;
            }
        }

        return new MapPart(asMap, asMatrix, rowStart, colStart, rows, cols);
    }

    private Optional<Monster> removeMonster(short monsterId) {
        return Optional.ofNullable(monsters.remove(monsterId))
                .map(it -> {
                    gameMap.get(it.getPosition()).removeMonster(monsterId);
                    return it;
                });
    }
}
