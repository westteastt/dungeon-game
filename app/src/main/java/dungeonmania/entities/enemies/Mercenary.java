package dungeonmania.entities.enemies;

import java.util.Optional;

import dungeonmania.Game;
import dungeonmania.battles.BattleStatistics;
import dungeonmania.entities.Entity;
import dungeonmania.entities.Interactable;
import dungeonmania.entities.Player;
import dungeonmania.entities.PotionListener;
import dungeonmania.entities.collectables.Treasure;
import dungeonmania.entities.collectables.potions.InvincibilityPotion;
import dungeonmania.entities.collectables.potions.InvisibilityPotion;
import dungeonmania.entities.collectables.potions.Potion;
import dungeonmania.entities.enemies.movement.AlliedMovement;
import dungeonmania.entities.enemies.movement.FleeMovement;
import dungeonmania.entities.enemies.movement.HostileMovement;
import dungeonmania.entities.enemies.movement.RandomMovement;
import dungeonmania.entities.powerups.Fortune;
import dungeonmania.entities.powerups.Powerup;
import dungeonmania.map.GameMap;
import dungeonmania.util.Position;

public class Mercenary extends Enemy implements Interactable, PotionListener {
    public static final int DEFAULT_BRIBE_AMOUNT = 1;
    public static final int DEFAULT_BRIBE_RADIUS = 1;
    public static final double DEFAULT_ATTACK = 5.0;
    public static final double DEFAULT_HEALTH = 10.0;

    private int bribeAmount = Mercenary.DEFAULT_BRIBE_AMOUNT;
    private int bribeRadius = Mercenary.DEFAULT_BRIBE_RADIUS;

    private double allyAttack;
    private double allyDefence;
    private boolean allied = false;

    public Mercenary(Position position, double health, double attack, int bribeAmount, int bribeRadius,
            double allyAttack, double allyDefence) {
        super(position, health, attack);
        setMovementStrategy(new HostileMovement());
        this.bribeAmount = bribeAmount;
        this.bribeRadius = bribeRadius;
        this.allyAttack = allyAttack;
        this.allyDefence = allyDefence;
    }

    public boolean isAllied() {
        return allied;
    }

    @Override
    public Optional<Powerup> getPowerup() {
        return Optional.of(new Fortune());
    }

    @Override
    public void onOverlap(GameMap map, Entity entity) {
        if (allied)
            return;
        super.onOverlap(map, entity);
    }

    /**
     * check whether the current mercenary can be bribed
     */
    private boolean canBeBribed(Player player) {
        Position playerPos = player.getPosition();
        int distance = Math.abs(playerPos.getX() - getPosition().getX())
                + Math.abs(playerPos.getY() - getPosition().getY());
        return distance <= bribeRadius && player.countEntityOfType(Treasure.class) >= bribeAmount;
    }

    /**
     * Take the bribe from the player
     */
    protected void bribe(Player player) {
        for (int i = 0; i < bribeAmount; i++) {
            player.use(Treasure.class);
        }

    }

    @Override
    public void interact(Player player, Game game) {
        allied = true;
        setMovementStrategy(new AlliedMovement());
        bribe(player);
    }

    @Override
    public boolean isInteractable(Player player) {
        return !allied && canBeBribed(player);
    }

    @Override
    public BattleStatistics getBattleStatistics() {
        if (!allied)
            return super.getBattleStatistics();
        return new BattleStatistics(0, allyAttack, allyDefence, 1, 1);
    }

    @Override
    public void notifyPotion(Potion potion) {
        if (allied)
            return;

        if (potion instanceof InvisibilityPotion)
            setMovementStrategy(new RandomMovement());
        if (potion instanceof InvincibilityPotion)
            setMovementStrategy(new FleeMovement());
    }

    @Override
    public void notifyNoPotion() {
        if (allied)
            return;

        setMovementStrategy(new HostileMovement());
    }
}
