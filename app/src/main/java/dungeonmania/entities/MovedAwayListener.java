package dungeonmania.entities;

import dungeonmania.map.GameMap;

/**
 * Apply to entities which react when another entity moves away from their position.
 */
public interface MovedAwayListener {
    /** Called whenever another entity moves away from this entity's position */
    public void onMovedAway(GameMap map, Entity entity);
}
