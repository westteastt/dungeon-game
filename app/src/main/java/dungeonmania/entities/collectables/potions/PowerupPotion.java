package dungeonmania.entities.collectables.potions;

import dungeonmania.entities.powerups.Powerup;
import dungeonmania.util.Position;

/**
 * A potion that gives the player a powerup for as long as it is in effect. These are dropped by enemies that are
 * killed outside of battle.
 */
public abstract class PowerupPotion extends Potion {
    public static final int DEFAULT_DURATION = 8;

    private Powerup powerup;

    public PowerupPotion(Position position, int duration, Powerup powerup) {
        super(position, duration);
        this.powerup = powerup;
    }

    public Powerup getPowerup() {
        return powerup;
    }
}
