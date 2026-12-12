package dungeonmania.entities.powerups;

import dungeonmania.battles.BattleStatistics;
import dungeonmania.entities.Entity;
import dungeonmania.entities.collectables.potions.PowerupPotion;
import dungeonmania.util.Position;

/**
 * A permanent buff the player receives by killing an enemy in battle.
 *
 * The player keeps their powerups in the order they were acquired, and each one gets a chance to change the part of
 * the game it affects in that order. Every hook has a default that changes nothing, so a powerup only overrides the
 * parts of the game it actually affects.
 */
public interface Powerup {
    /** Change the player's base battle statistics (eg Strength adds flat damage). */
    default BattleStatistics applyBuff(BattleStatistics origin) {
        return origin;
    }

    /** Change how many of a collectable resource the player gets from one pickup (eg Fortune adds one). */
    default int modifyPickupQuantity(int quantity) {
        return quantity;
    }

    /** Change how much durability the player's combat items lose in one battle (eg Fortune doubles it). */
    default int modifyDurabilityUse(int uses) {
        return uses;
    }

    /** Change how long a potion the player uses lasts, in ticks (eg Precise adds one). */
    default int modifyPotionDuration(int duration) {
        return duration;
    }

    /** Whether the player may pick up the given item while this powerup is active. */
    default boolean allowsPickUp(Entity item) {
        return true;
    }

    /** Whether the player can walk through walls and locked doors while this powerup is active. */
    default boolean allowsPassingObstacles() {
        return false;
    }

    /** Whether the player counts as armed while this powerup is active, even with no weapon (eg Strength). */
    default boolean actsAsArmed() {
        return false;
    }

    /** Whether gaining this powerup removes the powerup the player acquired most recently. */
    default boolean replacesLatestPowerup() {
        return false;
    }

    /** Whether this powerup is lost as soon as the player enters combat. */
    default boolean endsOnCombat() {
        return false;
    }

    /**
     * Create the potion that gives this powerup for a limited time. This is what an enemy drops when it is killed
     * outside of battle.
     */
    PowerupPotion toPotion(Position position, int duration);
}
