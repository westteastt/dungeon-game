package dungeonmania.entities.enemies.movement;

import dungeonmania.Game;
import dungeonmania.entities.enemies.Enemy;
import dungeonmania.util.Position;

/**
 * Chases the player along the shortest path.
 */
public class HostileMovement implements MovementStrategy {
    @Override
    public Position nextPosition(Game game, Enemy enemy) {
        return game.getMap().dijkstraPathFind(enemy.getPosition(), game.getPlayer().getPosition(), enemy);
    }
}
