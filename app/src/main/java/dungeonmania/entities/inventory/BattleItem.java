package dungeonmania.entities.inventory;

import dungeonmania.battles.BattleStatistics;
import dungeonmania.entities.collectables.Useable;

/**
 * An inventory item that takes part in battles, and wears out each time it is used (eg a sword).
 */
public interface BattleItem extends Useable {
    /**
     * Apply this item's buff to the player's battle statistics (eg a sword increases the player's attacking power).
     */
    BattleStatistics applyBuff(BattleStatistics origin);

    /** Returns the durability of the item. */
    int getDurability();
}
