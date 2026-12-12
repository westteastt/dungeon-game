package dungeonmania.entities.enemies.movement;

import dungeonmania.Game;
import dungeonmania.entities.Player;
import dungeonmania.entities.enemies.Enemy;
import dungeonmania.util.Position;

/**
 * Follows the player: waits while adjacent, otherwise pursues, and steps into the player's previous position if
 * the player has just moved away.
 */
public class AlliedMovement implements MovementStrategy {
    private boolean wasAdjacentToPlayer = false;

    @Override
    public Position nextPosition(Game game, Enemy enemy) {
        Player player = game.getPlayer();
        boolean isAdjacentToPlayer = Position.isAdjacent(player.getPosition(), enemy.getPosition());
        if (wasAdjacentToPlayer && !isAdjacentToPlayer) {
            return player.getPreviousDistinctPosition();
        }
        // If currently still adjacent, wait in place. Else pursue the player.
        Position nextPos = isAdjacentToPlayer ? enemy.getPosition()
                : game.getMap().dijkstraPathFind(enemy.getPosition(), player.getPosition(), enemy);
        wasAdjacentToPlayer = Position.isAdjacent(player.getPosition(), nextPos);
        return nextPos;
    }
}
