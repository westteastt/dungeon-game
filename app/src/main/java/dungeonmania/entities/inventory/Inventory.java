package dungeonmania.entities.inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import dungeonmania.entities.Entity;
import dungeonmania.entities.EntityFactory;
import dungeonmania.entities.buildables.Bow;
import dungeonmania.entities.buildables.BowRecipe;
import dungeonmania.entities.buildables.Recipe;
import dungeonmania.entities.buildables.ShieldRecipe;
import dungeonmania.entities.collectables.Sword;
import dungeonmania.entities.collectables.Useable;

/**
 * Represents the contents of the player's inventory, containing all their collected and crafted items.
 */
public class Inventory {
    private static final List<Recipe> RECIPES = List.of(new BowRecipe(), new ShieldRecipe());

    private List<InventoryItem> items = new ArrayList<>();

    /** Add the given item to the inventory */
    public boolean add(InventoryItem item) {
        items.add(item);
        return true;
    }

    /** Remove the given item from the inventory */
    public void remove(InventoryItem item) {
        items.remove(item);
    }

    /** Get the list of possible buildables */
    public List<String> getBuildables() {
        return RECIPES.stream()
                .filter(recipe -> recipe.findIngredients(this).isPresent())
                .map(Recipe::getName)
                .collect(Collectors.toList());
    }

    /**
     * Craft the buildable with the given name, using up its ingredients from the inventory.
     *
     * @param buildable name of the item to craft, eg "bow"
     * @param factory entity factory
     * @return the crafted item, or `null` if there is no such recipe or the supplies are missing
     */
    public InventoryItem build(String buildable, EntityFactory factory) {
        for (Recipe recipe : RECIPES) {
            if (!recipe.getName().equals(buildable))
                continue;
            Optional<List<InventoryItem>> ingredients = recipe.findIngredients(this);
            if (ingredients.isEmpty())
                return null;
            items.removeAll(ingredients.get());
            return recipe.create(factory);
        }
        return null;
    }

    /**
     * Return the first instance of an item matching the given type, or `null` if none are found.
     *
     * For example, to find the first piece of treasure, you could pass `Treasure.class`.
     *
     * This uses an `isInstance` check, so you can use interfaces and base classes too.
     */
    public <T> T getFirst(Class<T> itemType) {
        for (InventoryItem item : items)
            if (itemType.isInstance(item))
                return itemType.cast(item);
        return null;
    }

    /**
     * Return the number of items which match the given type.
     *
     * For example, to determine how rich the player is, you could pass `Treasure.class` to count their treasure.
     *
     * This uses an `isInstance` check, so you can use interfaces and base classes too.
     */
    public <T extends InventoryItem> int count(Class<T> itemType) {
        int count = 0;
        for (InventoryItem item : items)
            if (itemType.isInstance(item))
                count++;
        return count;
    }

    /** Return a reference to the entity with the given ID, else `null` if not found */
    public Entity getEntity(String entityId) {
        for (InventoryItem item : items)
            if (item.getId().equals(entityId))
                return item;
        return null;
    }

    /** Return all entities in the inventory */
    public List<Entity> getEntities() {
        return items.stream().map(Entity.class::cast).collect(Collectors.toList());
    }

    /**
     * Return a list of inventory items which match the given type.
     *
     * For example, to plunder the player's riches, you could pass `Treasure.class` to find all their treasure.
     *
     * This uses an `isInstance` check, so you can use interfaces and base classes too.
     */
    public <T> List<T> getEntities(Class<T> clz) {
        return items.stream().filter(clz::isInstance).map(clz::cast).collect(Collectors.toList());
    }

    /** Return whether the player has a sword or a bow. */
    public boolean hasWeapon() {
        return getFirst(Sword.class) != null || getFirst(Bow.class) != null;
    }

    /**
     * Returns a reference to the player's active weapon. If the player has a sword, it uses that, otherwise, it uses a
     * bow.
     *
     * If the player has no weapons, it returns `null`.
     */
    public Useable getWeapon() {
        Useable weapon = getFirst(Sword.class);
        if (weapon == null)
            return getFirst(Bow.class);
        return weapon;
    }

}
