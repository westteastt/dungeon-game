package dungeonmania.entities.buildables;

import java.util.List;
import java.util.Optional;

import dungeonmania.entities.EntityFactory;
import dungeonmania.entities.inventory.Inventory;
import dungeonmania.entities.inventory.InventoryItem;

/**
 * Describes how one buildable item is crafted: what it is called, which inventory items it uses up, and how to
 * create it.
 */
public interface Recipe {
    /** The name used to build this item, eg "bow". */
    String getName();

    /**
     * Find the items in the inventory that would be used up to craft this item, or an empty result if the inventory
     * does not have the supplies.
     */
    Optional<List<InventoryItem>> findIngredients(Inventory inventory);

    /** Create the crafted item. */
    InventoryItem create(EntityFactory factory);
}
