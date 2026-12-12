package dungeonmania.entities.enemies;

import java.util.Optional;

import dungeonmania.Game;
import dungeonmania.battles.BattleStatistics;
import dungeonmania.battles.Battleable;
import dungeonmania.entities.DestroyListener;
import dungeonmania.entities.Entity;
import dungeonmania.entities.OverlapListener;
import dungeonmania.entities.Player;
import dungeonmania.entities.PotionListener;
import dungeonmania.entities.enemies.movement.MovementStrategy;
import dungeonmania.entities.powerups.Powerup;
import dungeonmania.map.GameMap;
import dungeonmania.util.Position;

public abstract class Enemy extends Entity implements Battleable, OverlapListener, DestroyListener {
    private BattleStatistics battleStatistics;
    private MovementStrategy movementStrategy;
    private boolean defeatedInBattle = false;

    public Enemy(Position position, double health, double attack) {
        super(position.asLayer(Entity.CHARACTER_LAYER));
        battleStatistics = new BattleStatistics(health, attack, 0, BattleStatistics.DEFAULT_DAMAGE_MAGNIFIER,
                BattleStatistics.DEFAULT_ENEMY_DAMAGE_REDUCER);
    }

    @Override
    public boolean canMoveOnto(GameMap map, Entity entity) {
        return entity instanceof Player;
    }

    @Override
    public BattleStatistics getBattleStatistics() {
        return battleStatistics;
    }

    @Override
    public void onOverlap(GameMap map, Entity entity) {
        if (entity instanceof Player player) {
            map.getGame().battle(player, this);
        }
    }

    /** Record that the player killed this enemy in battle, so it grants its powerup instead of dropping a potion. */
    public void defeatedInBattle() {
        this.defeatedInBattle = true;
    }

    @Override
    public void onDestroy(GameMap map) {
        Game g = map.getGame();
        g.unsubscribe(getId());
        if (this instanceof PotionListener potionListener)
            map.getPlayer().removePotionListener(potionListener);
        if (!defeatedInBattle) {
            getPowerup().ifPresent(powerup -> g.getEntityFactory().spawnPowerupPotion(map, powerup, getPosition()));
        }
    }

    /**
     * The powerup the player receives for killing this enemy in battle. Enemies that grant nothing return an empty
     * result.
     */
    public Optional<Powerup> getPowerup() {
        return Optional.empty();
    }

    protected void setMovementStrategy(MovementStrategy movementStrategy) {
        this.movementStrategy = movementStrategy;
    }

    /**
     * Movement logic for the enemy.
     *
     * When called, this enemy should move to a new position. By default this follows the current movement
     * strategy; enemies with bespoke movement (e.g. Spider) override this.
     */
    public void move(Game game) {
        game.getMap().moveTo(this, movementStrategy.nextPosition(game, this));
    }
}
