package dungeonmania.entities.enemies.movement;

import java.util.List;
import java.util.Random;

import dungeonmania.Game;
import dungeonmania.entities.enemies.Enemy;
import dungeonmania.map.GameMap;
import dungeonmania.util.Position;

/**
 * Moves to a random cardinally adjacent position that the enemy can move onto, or stays put if there is none.
 */
public class RandomMovement implements MovementStrategy {
    private Random randGen = new Random();

    @Override
    public Position nextPosition(Game game, Enemy enemy) {
        GameMap map = game.getMap();
        List<Position> options = enemy.getPosition().getCardinallyAdjacentPositions().stream()
                .filter(p -> map.canMoveTo(enemy, p)).toList();
        if (options.isEmpty()) {
            return enemy.getPosition();
        }
        return options.get(randGen.nextInt(options.size()));
    }
}
