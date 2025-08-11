package pl.programowanieibiznes.mmorpgwebfluxserver.logic.map;

import lombok.Getter;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.creature.Creature;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.items.Corpse;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.items.Item;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.tiles.Tile;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.monster.Monster;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.moveitem.PushItemEffect;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.obstacle.Obstacle;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.player.Player;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.FieldView;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.IdsSequencer;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.MapJSONField;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class Field {
    @Getter
    private final Position position;
    private final Tile tile;

    private final Obstacle obstacle;

    private final Stack<Item> items;

    @Getter
    private final Map<Short, Player> players;
    private final Map<Short, Monster> monsters;

    private Field(Position position, Tile tile, Obstacle obstacle, Map<Short, Player> players, Map<Short, Monster> monsters, Stack<Item> items) {
        this.position = position;
        this.tile = tile;
        this.obstacle = obstacle;
        this.players = players;
        this.monsters = monsters;
        this.items = items;
    }

    public static Field fromJSON(MapJSONField jsonField) {
        final var tile = Tile.fromTypeId(jsonField.tileTypeId());

        if (Objects.nonNull(jsonField.obstacleTypeId())) {
            return withObstacle(new Position(jsonField.position().x(), jsonField.position().y()), tile, Obstacle.fromTypeId(jsonField.obstacleTypeId()));
        } else {
            return withNoObstacle(new Position(jsonField.position().x(), jsonField.position().y()), tile, new LinkedHashMap<>(), new LinkedHashMap<>(), new Stack<>());
        }
    }

    private static Field withObstacle(Position position, Tile tile, Obstacle obstacle) {
        return new Field(position, tile, obstacle, new LinkedHashMap<>(), new LinkedHashMap<>(), new Stack<>());
    }

    private static Field withNoObstacle(Position position, Tile tile, Map<Short, Player> players, Map<Short, Monster> monsters, Stack<Item> items) {
        return new Field(position, tile, null, players, monsters, items);
    }

    public void placePlayer(Player player) {
        this.players.put(player.getId(), player);
    }

    public void placeMonster(Monster monster) {
        this.monsters.put(monster.getId(), monster);
    }

    public void removePlayer(short playerId) {
        this.players.remove(playerId);
    }

    public void removeMonster(short monsterId) {
        this.monsters.remove(monsterId);
    }

    public Creature removeCreature(short creatureId) {
        if (IdsSequencer.isPlayerId(creatureId)) {
            return this.players.remove(creatureId);
        }

        return this.monsters.remove(creatureId);
    }

    public Corpse deadCreature(short creatureId, IdsSequencer idsSequencer) {
        final var deadCreature = removeCreature(creatureId);
        final var corpse = deadCreature.createCorpse(idsSequencer);
        this.items.push(corpse);
        return corpse;
    }

    public FieldView toVisibleObject() {
        return new FieldView(
                this.tile.toVisibleObject(),
                Optional.ofNullable(obstacle)
                        .map(Obstacle::toVisibleObject)
                        .orElse(null),
                this.items.stream()
                        .map(Item::toVisibleObject)
                        .collect(Collectors.toList()),
                getCreatures().values()
                        .stream()
                        .map(Creature::toCreatureView)
                        .collect(Collectors.toList())
        );
    }

    public boolean canWalkHere() {
        return tile != Tile.WATER &&
                getCreatures().isEmpty() &&
                hasNoObstacle();
    }

    public Set<Short> getAllCreaturesIds() {
        return getCreatures().keySet();
    }

    public Set<Short> getSpectatorsIds() {
        return this.players.keySet();
    }

    public boolean hasOtherCreature(short executorId) {
        return getCreatures().keySet()
                .stream()
                .anyMatch(it -> it != executorId);
    }

    public boolean hasCreature(short creatureId) {
        return getCreatures()
                .containsKey(creatureId);
    }

    public BigDecimal getSlowdownFactor() {
        return this.tile.getSlowdownFactor();
    }

    public Creature getFirstCreature(short executorId) {
        final var otherCreatures = getCreatures()
                .values()
                .stream()
                .filter(it -> it.getId() != executorId)
                .toList();

        if (otherCreatures.isEmpty()) {
            return null;
        }

        return otherCreatures.get(0);
    }

    public boolean hasPlayers() {
        return !this.players.isEmpty();
    }

    public Player getFirstPlayer() {
        return this.players
                .values()
                .stream()
                .findFirst()
                .orElseThrow();
    }

    public Set<Creature> getAllCreatures() {
        return new HashSet<>(getCreatures().values());
    }

    public boolean hasNoItems() {
        return this.items.empty();
    }

    public Item popFirstItem() {
        return this.items.pop();
    }

    public PushItemEffect calculatePushItemEffect() {
        if (tile == Tile.WATER) {
            return PushItemEffect.SINK;
        }

        return PushItemEffect.PLACE;
    }

    public void pushItem(Item item) {
        this.items.push(item);
    }

    public boolean hasObstacle() {
        return Objects.nonNull(obstacle);
    }

    private Map<Short, Creature> getCreatures() {
        final Map<Short, Creature> creaturesMap = new LinkedHashMap<>(players);
        creaturesMap.putAll(monsters);
        return creaturesMap;
    }

    private boolean hasNoObstacle() {
        return Objects.isNull(obstacle);
    }
}
