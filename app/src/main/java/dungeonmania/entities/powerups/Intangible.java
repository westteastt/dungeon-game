package dungeonmania.entities.powerups;

import dungeonmania.entities.Entity;
import dungeonmania.entities.collectables.Treasure;
import dungeonmania.entities.collectables.potions.IntangiblePotion;
import dungeonmania.entities.collectables.potions.PowerupPotion;
import dungeonmania.util.Position;

/**
 * Granted by killing a Spider. Lets the player walk through walls and locked doors, but costs them: gaining it removes
 * the powerup they acquired most recently, only Treasure can be picked up while it is active, and entering combat
 * removes it.
 */
public class Intangible implements Powerup {
    @Override
    public boolean allowsPickUp(Entity item) {
        return item instanceof Treasure;
    }

    @Override
    public boolean allowsPassingObstacles() {
        return true;
    }

    @Override
    public boolean replacesLatestPowerup() {
        return true;
    }

    @Override
    public boolean endsOnCombat() {
        return true;
    }

    @Override
    public PowerupPotion toPotion(Position position, int duration) {
        return new IntangiblePotion(position, duration, this);
    }
}
