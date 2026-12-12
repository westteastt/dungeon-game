package dungeonmania.entities.powerups;

import dungeonmania.battles.BattleStatistics;
import dungeonmania.entities.collectables.potions.PowerupPotion;
import dungeonmania.entities.collectables.potions.PrecisePotion;
import dungeonmania.util.Position;

/**
 * Granted by killing an Assassin. Triples the damage the player is dealing at the point it is applied, so it counts
 * the player's base attack and any earlier powerups (eg Strength), but not weapons or allies, which are added later.
 */
public class Precise implements Powerup {
    public static final double ATTACK_MULTIPLIER = 3;
    public static final int EXTRA_POTION_TICKS = 1;

    @Override
    public BattleStatistics applyBuff(BattleStatistics origin) {
        return new BattleStatistics(origin.getHealth(), origin.getAttack() * ATTACK_MULTIPLIER, origin.getDefence(),
                origin.getMagnifier(), origin.getReducer(), origin.isInvincible(), origin.isBattleEnabled());
    }

    @Override
    public int modifyPotionDuration(int duration) {
        return duration + EXTRA_POTION_TICKS;
    }

    @Override
    public PowerupPotion toPotion(Position position, int duration) {
        return new PrecisePotion(position, duration, this);
    }
}
