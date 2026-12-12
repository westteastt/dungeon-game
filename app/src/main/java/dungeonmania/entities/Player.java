package dungeonmania.entities;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.HashSet;

import dungeonmania.battles.BattleStatistics;
import dungeonmania.battles.Battleable;
import dungeonmania.entities.collectables.Bomb;
import dungeonmania.entities.collectables.Resource;
import dungeonmania.entities.collectables.Treasure;
import dungeonmania.entities.collectables.Useable;
import dungeonmania.entities.collectables.potions.InvincibilityPotion;
import dungeonmania.entities.collectables.potions.InvisibilityPotion;
import dungeonmania.entities.collectables.potions.Potion;
import dungeonmania.entities.collectables.potions.PowerupPotion;
import dungeonmania.entities.enemies.Enemy;
import dungeonmania.entities.enemies.Mercenary;
import dungeonmania.entities.inventory.Inventory;
import dungeonmania.entities.inventory.InventoryItem;
import dungeonmania.entities.powerups.Powerup;
import dungeonmania.map.GameMap;
import dungeonmania.util.Direction;
import dungeonmania.util.Position;

/**
 * The game's one and only player!
 *
 * The player object stores critical information about the player such as their inventory, potion queue and battle
 * statistics.
 */
public class Player extends Entity implements Battleable, OverlapListener {
    public static final double DEFAULT_ATTACK = 5.0;
    public static final double DEFAULT_HEALTH = 5.0;
    /** Stats used when the player goes into battle */
    private BattleStatistics battleStatistics;
    private Inventory inventory;
    /**
     * The player's queue of potions. Only one potion is ever in effect at once. Any potions activated while another
     * potion is active get queued here.
     */
    private Queue<Potion> queue = new LinkedList<>();
    /** Currently active potion, or `null` if the player is not experiencing any potion effects. */
    private Potion inEffect = null;
    private int nextTrigger = 0;
    /** Subscribers to player potion events */
    private Set<PotionListener> potionListeners = new HashSet<>();

    /** Powerups the player has gained from killing enemies, in the order they were acquired. */
    private List<Powerup> powerups = new ArrayList<>();

    /** Number of treasures the player has collected */
    private int collectedTreasureCount = 0;

    public Player(Position position, double health, double attack) {
        super(position);
        battleStatistics = new BattleStatistics(health, attack, 0, BattleStatistics.DEFAULT_DAMAGE_MAGNIFIER,
                BattleStatistics.DEFAULT_PLAYER_DAMAGE_REDUCER);
        inventory = new Inventory();
    }

    public int getCollectedTreasureCount() {
        return collectedTreasureCount;
    }

    public boolean hasWeapon() {
        return inventory.hasWeapon() || activePowerups().stream().anyMatch(Powerup::actsAsArmed);
    }

    public Useable getWeapon() {
        return inventory.getWeapon();
    }

    /** Returns a list of things that can be built by the player currently */
    public List<String> getBuildables() {
        return inventory.getBuildables();
    }

    /** Called when the player chooses to craft something. */
    public boolean build(String entity, EntityFactory factory) {
        InventoryItem item = inventory.build(entity, factory);
        if (item == null)
            return false;
        return inventory.add(item);
    }

    public void move(GameMap map, Direction direction) {
        this.setFacing(direction);
        map.moveTo(this, Position.translateBy(this.getPosition(), direction));
    }

    @Override
    public void onOverlap(GameMap map, Entity entity) {
        if (entity instanceof Enemy enemy) {
            if (enemy instanceof Mercenary mercenary && mercenary.isAllied())
                return;
            map.getGame().battle(this, enemy);
        }
    }

    @Override
    public boolean canMoveOnto(GameMap map, Entity entity) {
        return true;
    }

    public Entity getEntity(String itemUsedId) {
        return inventory.getEntity(itemUsedId);
    }

    public boolean pickUp(Entity item) {
        if (!activePowerups().stream().allMatch(powerup -> powerup.allowsPickUp(item)))
            return false;
        int quantity = 1;
        if (item instanceof Resource) {
            for (Powerup powerup : activePowerups()) {
                quantity = powerup.modifyPickupQuantity(quantity);
            }
        }
        boolean added = true;
        for (int i = 0; i < quantity; i++) {
            InventoryItem collected = (i == 0) ? (InventoryItem) item : ((Resource) item).duplicate();
            if (collected instanceof Treasure)
                collectedTreasureCount++;
            added = inventory.add(collected);
        }
        return added;
    }

    /** How much durability a combat item loses in one battle, after the player's powerups are applied. */
    public int getDurabilityUse() {
        int uses = 1;
        for (Powerup powerup : activePowerups()) {
            uses = powerup.modifyDurabilityUse(uses);
        }
        return uses;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Potion getEffectivePotion() {
        return inEffect;
    }

    /**
     * Use an item of the given type.
     *
     * This removes that item from the player's inventory. If the player has no such item, nothing happens.
     */
    public <T extends InventoryItem> void use(Class<T> itemType) {
        T item = inventory.getFirst(itemType);
        if (item != null)
            inventory.remove(item);
    }

    /** Called when the player places a bomb */
    public void use(Bomb bomb, GameMap map) {
        inventory.remove(bomb);
        bomb.onPutDown(map, getPosition());
    }

    /** Trigger next potion effect */
    public void triggerNext(int currentTick) {
        if (queue.isEmpty()) {
            inEffect = null;
            potionListeners.forEach(PotionListener::notifyNoPotion);
            return;
        }
        inEffect = queue.remove();
        if (inEffect instanceof PowerupPotion potion && potion.getPowerup().replacesLatestPowerup()) {
            removeLatestPowerup();
        }
        potionListeners.forEach(e -> e.notifyPotion(inEffect));
        nextTrigger = currentTick + getPotionDuration(inEffect);
    }

    /** How long the given potion lasts for this player. Permanent powerups (eg Precise) can lengthen it. */
    private int getPotionDuration(Potion potion) {
        int duration = potion.getDuration();
        for (Powerup powerup : powerups) {
            duration = powerup.modifyPotionDuration(duration);
        }
        return duration;
    }

    /** Called when the player consumes a potion */
    public void use(Potion potion, int tick) {
        inventory.remove(potion);
        queue.add(potion);
        if (inEffect == null) {
            triggerNext(tick);
        }
    }

    public void onTick(int tick) {
        if (inEffect == null || tick == nextTrigger) {
            triggerNext(tick);
        }
    }

    /** Remove given item from the player's inventory */
    public void remove(InventoryItem item) {
        inventory.remove(item);
    }

    @Override
    public BattleStatistics getBattleStatistics() {
        return battleStatistics;
    }

    public <T extends InventoryItem> int countEntityOfType(Class<T> itemType) {
        return inventory.count(itemType);
    }

    /**
     * Give the player a powerup. Powerups cannot be acquired while a potion is in effect.
     */
    public void acquirePowerup(Powerup powerup) {
        if (inEffect != null)
            return;
        if (powerup.replacesLatestPowerup()) {
            removeLatestPowerup();
        }
        powerups.add(powerup);
    }

    private void removeLatestPowerup() {
        if (!powerups.isEmpty()) {
            powerups.remove(powerups.size() - 1);
        }
    }

    /**
     * The powerups currently affecting the player: the ones they have acquired, in order, followed by the powerup
     * from the potion in effect (if it gives one).
     */
    private List<Powerup> activePowerups() {
        List<Powerup> active = new ArrayList<>(powerups);
        if (inEffect instanceof PowerupPotion potion) {
            active.add(potion.getPowerup());
        }
        return active;
    }

    /**
     * Called when the player enters combat. Ends any powerups, and any powerup potion in effect, that do not survive
     * a fight.
     */
    public void enterCombat() {
        powerups.removeIf(Powerup::endsOnCombat);
        if (inEffect instanceof PowerupPotion potion && potion.getPowerup().endsOnCombat()) {
            inEffect = null;
            potionListeners.forEach(PotionListener::notifyNoPotion);
        }
    }

    /** Whether the player can currently walk through walls and locked doors. */
    public boolean canPassObstacles() {
        return activePowerups().stream().anyMatch(Powerup::allowsPassingObstacles);
    }

    /** Apply the player's powerups, in the order they were acquired, to the given battle statistics. */
    public BattleStatistics applyPowerups(BattleStatistics origin) {
        BattleStatistics result = origin;
        for (Powerup powerup : activePowerups()) {
            result = powerup.applyBuff(result);
        }
        return result;
    }

    public BattleStatistics applyBuff(BattleStatistics origin) {
        if (inEffect instanceof InvincibilityPotion) {
            return BattleStatistics.applyBuff(origin, new BattleStatistics(0, 0, 0, 1, 1, true, true));
        } else if (inEffect instanceof InvisibilityPotion) {
            return BattleStatistics.applyBuff(origin, new BattleStatistics(0, 0, 0, 1, 1, false, false));
        }
        return origin;
    }

    public void registerPotionListener(PotionListener e) {
        potionListeners.add(e);

        if (getEffectivePotion() != null)
            e.notifyPotion(getEffectivePotion());
    }

    public void removePotionListener(PotionListener e) {
        potionListeners.remove(e);
    }
}
