package pl.programowanieibiznes.mmorpgwebfluxserver.logic.map;

import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.Direction;
import pl.programowanieibiznes.mmorpgwebfluxserver.logicinterfaces.PositionView;

import java.util.List;

public record Position(short x, short y) {

    public Position(int x, int y) {
        this((short) x, (short) y);
    }

    public static Position of(PositionView positionView) {
        return new Position(positionView.x(), positionView.y());
    }

    public Position left() {
        return new Position((short) (x - 1), y);
    }

    public Position up() {
        return new Position(x, (short) (y - 1));
    }

    public Position right() {
        return new Position((short) (x + 1), y);
    }

    public Position down() {
        return new Position(x, (short) (y + 1));
    }

    public Position moveBy(Direction direction) {
        return switch (direction) {
            case Direction.LEFT -> left();
            case Direction.UP -> up();
            case Direction.RIGHT -> right();
            case Direction.DOWN -> down();
        };
    }

    public Direction directionTo(Position other) {
        int dx = other.x() - this.x();
        int dy = other.y() - this.y();

        if ((Math.abs(dx) == 1 && dy == 0) || (dx == 0 && Math.abs(dy) == 1)) {

            return switch (dx * 10 + dy) {
                case -10 -> Direction.LEFT;
                case 10 -> Direction.RIGHT;
                case -1 -> Direction.UP;
                case 1 -> Direction.DOWN;
                default -> throw new IllegalArgumentException("Unknown direction");
            };
        } else {
            throw new IllegalArgumentException("Positions are not next to each other");
        }
    }

    public PositionView toVisibleObject() {
        return new PositionView(x, y);
    }

    public boolean isNextTo(Position other) {
        return Math.abs(x - other.x) <= 1 && Math.abs(y - other.y) <= 1;
    }

    public boolean isVisible(Position other) {
        return Math.abs(x - other.x) <= MapConfig.VISIBLE_DISTANCE_X && Math.abs(y - other.y) <= MapConfig.VISIBLE_DISTANCE_Y;
    }

    public List<Position> nearbyPositions() {
        return List.of(
                new Position(x - 1, y - 1),
                left(),
                new Position(x - 1, y + 1),
                down(),
                up(),
                new Position(x + 1, y - 1),
                right(),
                new Position(x + 1, y + 1)
        );
    }
}
