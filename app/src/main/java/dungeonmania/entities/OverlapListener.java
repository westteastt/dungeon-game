package dungeonmania.entities;

import dungeonmania.map.GameMap;

/**
 * Apply to entities which react when another entity moves onto their position (eg triggering battles, collecting
 * items, teleporting).
 */
public interface OverlapListener {
    /** Called whenever another entity overlaps with this entity's position */
    public void onOverlap(GameMap map, Entity entity);
}
