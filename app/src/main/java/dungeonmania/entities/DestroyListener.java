package dungeonmania.entities;

import dungeonmania.map.GameMap;

/**
 * Apply to entities which need to clean up when they are destroyed (eg unsubscribing from game ticks).
 */
public interface DestroyListener {
    /** Called when this entity is destroyed (ie removed from the game map). */
    public void onDestroy(GameMap gameMap);
}
