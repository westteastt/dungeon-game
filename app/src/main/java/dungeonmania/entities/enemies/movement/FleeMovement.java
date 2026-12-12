package dungeonmania.entities.enemies.movement;

import dungeonmania.Game;
import dungeonmania.entities.enemies.Enemy;
import dungeonmania.map.GameMap;
import dungeonmania.util.Direction;
import dungeonmania.util.Position;

/**
 * Moves directly away from the player where possible.
 */
public class FleeMovement implements MovementStrategy {
    @Override
    public Position nextPosition(Game game, Enemy enemy) {
        GameMap map = game.getMap();
        Position current = enemy.getPosition();
        // Check whether the enemy should flee left or right & up or down
        Position plrDiff = Position.calculatePositionBetween(map.getPlayer().getPosition(), current);
        Position moveX = (plrDiff.getX() >= 0) ? Position.translateBy(current, Direction.RIGHT)
                : Position.translateBy(current, Direction.LEFT);
        Position moveY = (plrDiff.getY() >= 0) ? Position.translateBy(current, Direction.DOWN)
                : Position.translateBy(current, Direction.UP);
        // If on the same Y axis and can flee left or right, do so.
        if (plrDiff.getY() == 0 && map.canMoveTo(enemy, moveX))
            return moveX;
        // Or if on the same X axis and can flee up or down, do so.
        if (plrDiff.getX() == 0 && map.canMoveTo(enemy, moveY))
            return moveY;
        // Prioritise Y movement if further away on the X axis, otherwise prioritise X movement
        Position first = Math.abs(plrDiff.getX()) >= Math.abs(plrDiff.getY()) ? moveY : moveX;
        Position second = first == moveY ? moveX : moveY;
        if (map.canMoveTo(enemy, first))
            return first;
        if (map.canMoveTo(enemy, second))
            return second;
        return current;
    }
}
