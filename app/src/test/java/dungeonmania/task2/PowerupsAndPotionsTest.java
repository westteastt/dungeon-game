package dungeonmania.task2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dungeonmania.DungeonManiaController;
import dungeonmania.exceptions.InvalidActionException;
import dungeonmania.mvp.TestUtils;
import dungeonmania.response.models.DungeonResponse;
import dungeonmania.util.Direction;
import dungeonmania.util.Position;

/**
 * Functional tests for Option B (powerups and potions), run through the controller.
 *
 * With the shared config the player does attack / 5 damage per round to an enemy, so a base player (attack 5) deals 1,
 * Strength (+10) deals 3 and Precise (x3) deals 3.
 */
public class PowerupsAndPotionsTest {
    private static final String CONFIG = "c_task2_powerups";
    private static final double DELTA = 0.0001;

    /** Damage dealt to the enemy in the first round of the given battle (as a positive number). */
    private static double damageInBattle(DungeonResponse res, int battleIndex) {
        return -res.getBattles().get(battleIndex).getRounds().get(0).getDeltaEnemyHealth();
    }

    /** Keep moving right until the given number of battles have happened (or give up after a few ticks). */
    private static DungeonResponse tickUntilBattles(DungeonManiaController dmc, DungeonResponse res, int battles) {
        for (int i = 0; i < 4 && res.getBattles().size() < battles; i++) {
            res = dmc.tick(Direction.RIGHT);
        }
        return res;
    }

    @Test
    @DisplayName("Killing a ZombieToast grants Strength, which adds flat damage even without a weapon")
    public void strengthIncreasesDamage() {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_strengthDamage", CONFIG);

        res = dmc.tick(Direction.RIGHT);
        res = tickUntilBattles(dmc, res, 2);

        assertEquals(2, res.getBattles().size());
        assertEquals(1.0, damageInBattle(res, 0), DELTA);
        assertEquals(3.0, damageInBattle(res, 1), DELTA);
    }

    @Test
    @DisplayName("Strength makes the player act as though they have a weapon, so they can destroy a spawner")
    public void strengthActsAsWeapon() throws InvalidActionException {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_strengthSpawner", CONFIG);
        String spawnerId = TestUtils.getEntities(res, "zombie_toast_spawner").get(0).getId();

        // kill the zombie to gain Strength, which is enough to destroy the adjacent spawner with no weapon
        res = dmc.tick(Direction.RIGHT);
        assertEquals(0, TestUtils.countType(res, "zombie_toast"));
        assertEquals(0, TestUtils.getInventory(res, "sword").size());
        res = dmc.interact(spawnerId);
        assertEquals(0, TestUtils.countType(res, "zombie_toast_spawner"));
    }

    @Test
    @DisplayName("Killing a Mercenary grants Fortune, adding 1 to each Treasure, Wood and Arrow collected")
    public void fortuneIncreasesCollectables() {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_fortuneCollectables", CONFIG);

        res = dmc.tick(Direction.RIGHT);
        assertEquals(1, res.getBattles().size());

        res = dmc.tick(Direction.RIGHT);
        assertEquals(2, TestUtils.getInventory(res, "treasure").size());
        res = dmc.tick(Direction.RIGHT);
        assertEquals(2, TestUtils.getInventory(res, "wood").size());
        res = dmc.tick(Direction.RIGHT);
        assertEquals(2, TestUtils.getInventory(res, "arrow").size());
    }

    @Test
    @DisplayName("Fortune powerups stack: two Mercenary kills give 3 Treasure per pickup")
    public void fortuneStacks() {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_fortuneStacks", CONFIG);

        res = dmc.tick(Direction.RIGHT);
        res = tickUntilBattles(dmc, res, 2);
        assertEquals(2, res.getBattles().size());

        // walk onto the treasure at (4, 1)
        while (!TestUtils.getPlayerPos(res).equals(new Position(4, 1))) {
            res = dmc.tick(Direction.RIGHT);
        }
        assertEquals(3, TestUtils.getInventory(res, "treasure").size());
    }

    @Test
    @DisplayName("Fortune doubles the durability a battle uses up")
    public void fortuneDoublesDurability() {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_fortuneDurability", CONFIG);

        // kill the first mercenary (Fortune), then pick up the sword and fight the second mercenary
        res = dmc.tick(Direction.RIGHT);
        assertEquals(1, res.getBattles().size());
        res = dmc.tick(Direction.RIGHT);
        assertEquals(2, res.getBattles().size());

        // the sword has durability 2, and one battle with Fortune uses 2, so it breaks
        assertEquals(0, TestUtils.getInventory(res, "sword").size());
    }

    @Test
    @DisplayName("Killing a Spider grants Intangible, letting the player walk through walls")
    public void intangibleWalksThroughWalls() {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_intangibleWall", CONFIG);

        res = dmc.tick(Direction.RIGHT);
        assertEquals(1, res.getBattles().size());

        res = dmc.tick(Direction.RIGHT);
        assertEquals(new Position(3, 1), TestUtils.getPlayerPos(res));
    }

    @Test
    @DisplayName("While Intangible the player can only pick up Treasure")
    public void intangibleOnlyPicksUpTreasure() {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_intangibleWall", CONFIG);

        res = dmc.tick(Direction.RIGHT);
        res = dmc.tick(Direction.RIGHT);
        res = dmc.tick(Direction.RIGHT);
        assertEquals(new Position(4, 1), TestUtils.getPlayerPos(res));
        assertEquals(0, TestUtils.getInventory(res, "wood").size());

        res = dmc.tick(Direction.RIGHT);
        assertEquals(1, TestUtils.getInventory(res, "treasure").size());
    }

    @Test
    @DisplayName("Intangible lets the player walk through a locked door")
    public void intangibleWalksThroughLockedDoor() {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_intangibleDoor", CONFIG);

        res = dmc.tick(Direction.RIGHT);
        res = dmc.tick(Direction.RIGHT);
        assertEquals(new Position(3, 1), TestUtils.getPlayerPos(res));
    }

    @Test
    @DisplayName("Entering combat with another enemy removes Intangible")
    public void intangibleRemovedByCombat() {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_intangibleRemoved", CONFIG);

        // kill the spider, then walk into the wall at (3, 1) while Intangible
        res = dmc.tick(Direction.RIGHT);
        res = dmc.tick(Direction.RIGHT);
        assertEquals(new Position(3, 1), TestUtils.getPlayerPos(res));

        // step out onto the mercenary, which starts a second battle and removes Intangible
        res = dmc.tick(Direction.RIGHT);
        assertEquals(2, res.getBattles().size());
        assertEquals(new Position(4, 1), TestUtils.getPlayerPos(res));

        // the wall now blocks the player again
        res = dmc.tick(Direction.LEFT);
        assertEquals(new Position(4, 1), TestUtils.getPlayerPos(res));
    }

    @Test
    @DisplayName("Killing an Assassin grants Precise, tripling the damage the player deals")
    public void preciseTriplesDamage() {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_preciseDamage", CONFIG);

        res = dmc.tick(Direction.RIGHT);
        res = tickUntilBattles(dmc, res, 2);

        assertEquals(2, res.getBattles().size());
        assertEquals(1.0, damageInBattle(res, 0), DELTA);
        assertEquals(3.0, damageInBattle(res, 1), DELTA);
    }

    @Test
    @DisplayName("Precise multiplies the damage after Strength has been added: (5 + 10) * 3")
    public void preciseAppliesAfterStrength() {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_preciseAndStrength", CONFIG);

        // kill the zombie and then the assassin, while the mercenary catches up from behind
        res = dmc.tick(Direction.RIGHT);
        assertEquals(2, res.getBattles().size());
        res = dmc.tick(Direction.LEFT);

        assertEquals(3, res.getBattles().size());
        // zombie (no powerups), assassin (Strength only), mercenary (Strength then Precise)
        assertEquals(1.0, damageInBattle(res, 0), DELTA);
        assertEquals(3.0, damageInBattle(res, 1), DELTA);
        assertEquals(9.0, damageInBattle(res, 2), DELTA);
    }

    @Test
    @DisplayName("Bribing an Assassin wastes the gold and it stays hostile")
    public void assassinCannotBeBribed() throws InvalidActionException {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_assassinBribe", CONFIG);

        res = dmc.tick(Direction.RIGHT);
        assertEquals(1, TestUtils.getInventory(res, "treasure").size());

        String assassinId = TestUtils.getEntities(res, "assassin").get(0).getId();
        res = dmc.interact(assassinId);
        assertEquals(0, TestUtils.getInventory(res, "treasure").size());
        assertEquals(1, TestUtils.countType(res, "assassin"));

        // an ally would not fight the player, but the assassin still does
        res = tickUntilBattles(dmc, res, 1);
        assertEquals(1, res.getBattles().size());
    }

    @Test
    @DisplayName("An enemy killed by a bomb drops a potion instead of granting a powerup")
    public void bombKillDropsPotion() throws InvalidActionException {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_bombKillDropsPotion", CONFIG);

        // push the boulder onto the switch, pick up the bomb and place it next to the active switch
        res = dmc.tick(Direction.RIGHT);
        res = dmc.tick(Direction.DOWN);
        res = dmc.tick(Direction.RIGHT);
        res = dmc.tick(TestUtils.getInventory(res, "bomb").get(0).getId());

        assertEquals(0, TestUtils.countType(res, "zombie_toast"));
        assertEquals(0, res.getBattles().size());
        assertEquals(1, TestUtils.countType(res, "strength_potion"));
        assertTrue(TestUtils.entityAtPosition(res, "strength_potion", new Position(7, 3)));
    }

    /** Push the boulder onto the switch, pick up the bomb and place it, so it explodes with the enemy in range. */
    private static DungeonResponse explodeBomb(DungeonManiaController dmc) throws InvalidActionException {
        DungeonResponse res = dmc.tick(Direction.RIGHT);
        res = dmc.tick(Direction.DOWN);
        res = dmc.tick(Direction.RIGHT);
        return dmc.tick(TestUtils.getInventory(res, "bomb").get(0).getId());
    }

    @Test
    @DisplayName("A Mercenary killed by a bomb drops a FortunePotion")
    public void bombKillMercenaryDropsFortunePotion() throws InvalidActionException {
        DungeonManiaController dmc = new DungeonManiaController();
        dmc.newGame("d_task2_bombKillMercenary", CONFIG);
        DungeonResponse res = explodeBomb(dmc);

        assertEquals(0, TestUtils.countType(res, "mercenary"));
        assertEquals(1, TestUtils.countType(res, "fortune_potion"));
    }

    @Test
    @DisplayName("An Assassin killed by a bomb drops a PrecisePotion")
    public void bombKillAssassinDropsPrecisePotion() throws InvalidActionException {
        DungeonManiaController dmc = new DungeonManiaController();
        dmc.newGame("d_task2_bombKillAssassin", CONFIG);
        DungeonResponse res = explodeBomb(dmc);

        assertEquals(0, TestUtils.countType(res, "assassin"));
        assertEquals(1, TestUtils.countType(res, "precise_potion"));
    }

    @Test
    @DisplayName("A Spider killed by a bomb drops an IntangiblePotion")
    public void bombKillSpiderDropsIntangiblePotion() throws InvalidActionException {
        DungeonManiaController dmc = new DungeonManiaController();
        dmc.newGame("d_task2_bombKillSpider", CONFIG);
        DungeonResponse res = explodeBomb(dmc);

        assertEquals(0, TestUtils.countType(res, "spider"));
        assertEquals(1, TestUtils.countType(res, "intangible_potion"));
    }

    @Test
    @DisplayName("Drinking a StrengthPotion gives the Strength effect while it lasts")
    public void strengthPotionBoostsDamage() throws InvalidActionException {
        DungeonManiaController dmc = new DungeonManiaController();
        dmc.newGame("d_task2_strengthPotion", "c_task2_longPotions");
        DungeonResponse res = explodeBomb(dmc);
        assertEquals(1, TestUtils.countType(res, "strength_potion"));

        // walk over to the dropped potion and drink it
        while (TestUtils.getInventory(res, "strength_potion").isEmpty()) {
            res = dmc.tick(Direction.RIGHT);
        }
        res = dmc.tick(TestUtils.getFirstItemId(res, "strength_potion"));
        assertEquals(0, TestUtils.getInventory(res, "strength_potion").size());
        assertEquals(0, res.getBattles().size());

        // the mercenary arrives, and the player deals (5 + 10) / 5 damage per round instead of 5 / 5
        for (int i = 0; i < 30 && res.getBattles().isEmpty(); i++) {
            res = dmc.tick(Direction.RIGHT);
        }
        assertEquals(1, res.getBattles().size());
        assertEquals(3.0, damageInBattle(res, 0), DELTA);
    }

    @Test
    @DisplayName("No powerups are acquired from a kill made while a potion is in effect")
    public void potionBlocksNewPowerups() throws InvalidActionException {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_potionBlocksPowerups", CONFIG);

        // pick up and drink the invincibility potion, then kill the mercenary while it is still in effect
        res = dmc.tick(Direction.RIGHT);
        res = dmc.tick(TestUtils.getFirstItemId(res, "invincibility_potion"));
        res = dmc.tick(Direction.RIGHT);
        res = dmc.tick(Direction.RIGHT);
        res = dmc.tick(Direction.RIGHT);
        assertEquals(1, res.getBattles().size());
        assertEquals(0, TestUtils.countType(res, "mercenary"));

        // the potion has now worn off, and a Fortune powerup would have doubled this pickup
        res = dmc.tick(Direction.LEFT);
        res = dmc.tick(Direction.DOWN);
        assertEquals(1, TestUtils.getInventory(res, "treasure").size());
    }

    @Test
    @DisplayName("Gaining Intangible removes the powerup acquired most recently")
    public void intangibleRemovesLatestPowerup() {
        DungeonManiaController dmc = new DungeonManiaController();
        DungeonResponse res = dmc.newGame("d_task2_spiderRemovesPowerup", CONFIG);

        // kill the zombie (Strength), then the spider (Intangible, which replaces Strength)
        res = dmc.tick(Direction.RIGHT);
        res = dmc.tick(Direction.RIGHT);
        assertEquals(2, res.getBattles().size());
        assertEquals(3.0, damageInBattle(res, 1), DELTA);

        // the mercenary catching up is fought without any Strength
        res = dmc.tick(Direction.LEFT);
        assertEquals(3, res.getBattles().size());
        assertEquals(1.0, damageInBattle(res, 2), DELTA);
    }
}
