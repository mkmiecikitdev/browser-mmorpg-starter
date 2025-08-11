package pl.programowanieibiznes.mmorpgwebfluxserver.logic.pathfinding;

import lombok.RequiredArgsConstructor;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.GameState;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.gamestate.MapPart;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Field;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.Position;
import pl.programowanieibiznes.mmorpgwebfluxserver.logic.player.Player;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Direction;

import java.util.*;
import java.util.stream.Collectors;

import static pl.programowanieibiznes.mmorpgwebfluxserver.logic.map.MapConfig.*;

@RequiredArgsConstructor
public class PathFinder {

    private final GameState gameState;

    public Optional<Queue<Direction>> findPath(Position start, Position finish) {
        final var mapPart = gameState.getPart(start, VISIBLE_ROWS, VISIBLE_COLUMNS);

        final Map<Position, Field> subMap = mapPart.asMap();

        if (!mapPart.contains(finish)) {
            return Optional.empty();
        }

        Map<Position, Integer> gScore = new HashMap<>();
        Map<Position, Integer> fScore = new HashMap<>();
        gScore.put(start, 0);
        fScore.put(start, heuristic(start, finish));

        PriorityQueue<Position> openSet = new PriorityQueue<>(Comparator.comparingInt(pos -> fScore.getOrDefault(pos, Integer.MAX_VALUE)));
        openSet.add(start);

        Set<Position> closedSet = new HashSet<>();
        Map<Position, Position> cameFrom = new HashMap<>();

        while (!openSet.isEmpty()) {
            Position current = openSet.poll();

            if (current.equals(finish)) {
                return Optional.of(reconstructPath(cameFrom, current));
            }

            closedSet.add(current);

            List<Position> neighbors = getNeighbors(current, mapPart);

            for (Position neighbor : neighbors) {
                if (closedSet.contains(neighbor)) {
                    continue;
                }
                Field field = subMap.get(neighbor);
                if (field == null || !field.canWalkHere()) {
                    continue;
                }

                int tentativeGScore = gScore.get(current) + distBetween(current, neighbor);

                if (tentativeGScore < gScore.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                    cameFrom.put(neighbor, current);
                    gScore.put(neighbor, tentativeGScore);
                    fScore.put(neighbor, tentativeGScore + heuristic(neighbor, finish));

                    if (!openSet.contains(neighbor)) {
                        openSet.add(neighbor);
                    }
                }
            }
        }

        return Optional.empty();
    }

    public Optional<Direction> findNextDirection(Position start, Position finish) {
        final var mapPart = gameState.getPart(start, (short) (ROWS_OF_MONSTER_VISION * 1.5), (short) (COLS_OF_MONSTER_VISION * 1.5));
        final var subMap = mapPart.asMap();

        if (!mapPart.contains(finish)) {
            return Optional.empty();
        }

        final var targetPositions = getAdjacentPositions(finish, mapPart)
                .stream()
                .filter(pos -> {
                    final var field = subMap.get(pos);
                    return field != null && field.canWalkHere();
                })
                .toList();

        if (targetPositions.isEmpty()) {
            return Optional.empty();
        }

        final Set<Position> visited = new HashSet<>();
        final Queue<Position> queue = new LinkedList<>();
        final Map<Position, Position> cameFrom = new HashMap<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            final var current = queue.poll();

            if (targetPositions.contains(current)) {
                return reconstructDirection(cameFrom, current, start);
            }

            List<Position> neighbors = getNeighbors(current, mapPart);

            for (Position neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    Field neighborField = subMap.get(neighbor);
                    if (neighborField != null && neighborField.canWalkHere()) {
                        visited.add(neighbor);
                        queue.add(neighbor);
                        cameFrom.put(neighbor, current);
                    }
                }
            }
        }

        return Optional.empty();
    }

    public Optional<Player> findNearestPlayer(Position start) {
        final var mapPart = gameState.getPart(start, (short) (ROWS_OF_MONSTER_VISION * 1.5), (short) (COLS_OF_MONSTER_VISION * 1.5));
        final var subMap = mapPart.asMap();

        Set<Position> visited = new HashSet<>();
        Queue<Position> queue = new LinkedList<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            final var currentPos = queue.poll();
            final var currentField = subMap.get(currentPos);

            if (currentField.hasPlayers()) {
                return Optional.of(currentField.getFirstPlayer());
            }

            final var possibleTarget = currentPos.nearbyPositions()
                    .stream()
                    .map(subMap::get)
                    .filter(Objects::nonNull)
                    .filter(Field::hasPlayers)
                    .map(Field::getFirstPlayer)
                    .findFirst()
                    .orElse(null);

            if (Objects.nonNull(possibleTarget)) {
                return Optional.of(possibleTarget);
            }

            getNeighbors(currentPos, mapPart)
                    .forEach(neighbor -> {
                        if (!visited.contains(neighbor)) {
                            final var neighborField = subMap.get(neighbor);

                            if (neighborField.canWalkHere()) {
                                visited.add(neighbor);
                                queue.add(neighbor);
                            }
                        }
                    });
        }

        return Optional.empty();
    }

    private Optional<Direction> reconstructDirection(Map<Position, Position> cameFrom, Position target, Position start) {
        List<Position> path = new ArrayList<>();
        Position current = target;

        while (cameFrom.containsKey(current)) {
            path.add(current);
            current = cameFrom.get(current);
        }

        if (!current.equals(start)) {
            return Optional.empty();
        }

        Collections.reverse(path);

        if (path.isEmpty()) {
            return Optional.empty();
        }

        Position firstStep = path.get(0);
        Direction direction = start.directionTo(firstStep);

        return Optional.of(direction);
    }

    private List<Position> getNeighbors(Position pos, MapPart mapPart) {
        List<Position> neighbors = new ArrayList<>();
        short x = pos.x();
        short y = pos.y();

        if (x > mapPart.colStart()) {
            neighbors.add(pos.left());
        }
        if (x < mapPart.colStart() + mapPart.cols() - 1) {
            neighbors.add(pos.right());
        }
        if (y > mapPart.rowStart()) {
            neighbors.add(pos.up());
        }
        if (y < mapPart.rowStart() + mapPart.rows() - 1) {
            neighbors.add(pos.down());
        }

        return neighbors;
    }

    private List<Position> getAdjacentPositions(Position pos, MapPart mapPart) {
        return pos.nearbyPositions()
                .stream()
                .filter(mapPart::contains)
                .collect(Collectors.toList());
    }

    private Queue<Direction> reconstructPath(Map<Position, Position> cameFrom, Position current) {
        Deque<Direction> pathDirections = new ArrayDeque<>();
        while (cameFrom.containsKey(current)) {
            Position prev = cameFrom.get(current);
            Direction dir = prev.directionTo(current);
            pathDirections.addFirst(dir);
            current = prev;
        }
        return new LinkedList<>(pathDirections);
    }

    private int heuristic(Position a, Position b) {
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y());
    }

    private int distBetween(Position a, Position b) {
        return 1;
    }
}
