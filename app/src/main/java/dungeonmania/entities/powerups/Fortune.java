package dungeonmania.entities.powerups;

import dungeonmania.entities.collectables.potions.FortunePotion;
import dungeonmania.entities.collectables.potions.PowerupPotion;
import dungeonmania.util.Position;

/**
 * Granted by killing a Mercenary. Each pickup of a collectable resource gives one more of it, but combat items lose
 * durability twice as fast.
 */
public class Fortune implements Powerup {
    public static final int EXTRA_PICKUPS = 1;
    public static final int DURABILITY_MULTIPLIER = 2;

    @Override
    public int modifyPickupQuantity(int quantity) {
        return quantity + EXTRA_PICKUPS;
    }

    @Override
    public int modifyDurabilityUse(int uses) {
        return uses * DURABILITY_MULTIPLIER;
    }

    @Override
    public PowerupPotion toPotion(Position position, int duration) {
        return new FortunePotion(position, duration, this);
    }
}
