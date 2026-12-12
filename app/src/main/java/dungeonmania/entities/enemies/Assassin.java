package dungeonmania.entities.enemies;

import java.util.Optional;

import dungeonmania.Game;
import dungeonmania.entities.Player;
import dungeonmania.entities.powerups.Powerup;
import dungeonmania.entities.powerups.Precise;
import dungeonmania.util.Position;

/**
 * A powerful mercenary that cannot be bribed: attempting a bribe wastes the gold and it stays hostile.
 */
public class Assassin extends Mercenary {
    public static final double DEFAULT_ATTACK = 10.0;
    public static final double DEFAULT_HEALTH = 10.0;

    public Assassin(Position position, double health, double attack, int bribeAmount, int bribeRadius,
            double allyAttack, double allyDefence) {
        super(position, health, attack, bribeAmount, bribeRadius, allyAttack, allyDefence);
    }

    @Override
    public void interact(Player player, Game game) {
        bribe(player);
    }

    @Override
    public Optional<Powerup> getPowerup() {
        return Optional.of(new Precise());
    }
}
