package dungeonmania.entities.enemies.movement;

import dungeonmania.Game;
import dungeonmania.entities.enemies.Enemy;
import dungeonmania.util.Position;

/**
 * A way for an enemy to choose where it moves to on its next tick.
 */
public interface MovementStrategy {
    /**
     * @return the position the enemy should try to move to this tick
     */
    Position nextPosition(Game game, Enemy enemy);
}
