package dungeonmania.entities.collectables;

import dungeonmania.entities.inventory.InventoryItem;

/**
 * A collectable resource (Treasure, Wood or Arrows). Powerups can change how many of these the player gets from a
 * single pickup, so a resource must be able to produce another copy of itself.
 */
public interface Resource {
    /** Create another resource of the same kind. */
    InventoryItem duplicate();
}
