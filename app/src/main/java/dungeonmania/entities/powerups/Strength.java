package dungeonmania.entities.powerups;

import dungeonmania.battles.BattleStatistics;
import dungeonmania.entities.collectables.potions.PowerupPotion;
import dungeonmania.entities.collectables.potions.StrengthPotion;
import dungeonmania.util.Position;

/**
 * Granted by killing a ZombieToast. Adds a flat amount of damage per combat round.
 */
public class Strength implements Powerup {
    public static final double DEFAULT_DAMAGE = 1.0;

    private double damage;

    public Strength(double damage) {
        this.damage = damage;
    }

    @Override
    public BattleStatistics applyBuff(BattleStatistics origin) {
        return BattleStatistics.applyBuff(origin, new BattleStatistics(0, damage, 0, 1, 1));
    }

    @Override
    public boolean actsAsArmed() {
        return true;
    }

    @Override
    public PowerupPotion toPotion(Position position, int duration) {
        return new StrengthPotion(position, duration, this);
    }
}
