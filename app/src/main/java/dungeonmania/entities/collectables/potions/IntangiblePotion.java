package dungeonmania.entities.collectables.potions;

import dungeonmania.entities.powerups.Intangible;
import dungeonmania.util.Position;

public class IntangiblePotion extends PowerupPotion {
    public IntangiblePotion(Position position, int duration, Intangible powerup) {
        super(position, duration, powerup);
    }
}
