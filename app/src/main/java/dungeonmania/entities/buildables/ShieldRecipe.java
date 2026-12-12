package dungeonmania.entities.buildables;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dungeonmania.entities.EntityFactory;
import dungeonmania.entities.collectables.Key;
import dungeonmania.entities.collectables.Treasure;
import dungeonmania.entities.collectables.Wood;
import dungeonmania.entities.inventory.Inventory;
import dungeonmania.entities.inventory.InventoryItem;

/**
 * A shield is crafted from 2 wood and either 1 treasure or 1 key. Treasure is used up first if the player has both.
 */
public class ShieldRecipe implements Recipe {
    @Override
    public String getName() {
        return "shield";
    }

    @Override
    public Optional<List<InventoryItem>> findIngredients(Inventory inventory) {
        List<Wood> wood = inventory.getEntities(Wood.class);
        List<Treasure> treasure = inventory.getEntities(Treasure.class);
        List<Key> keys = inventory.getEntities(Key.class);
        if (wood.size() < 2 || (treasure.isEmpty() && keys.isEmpty())) {
            return Optional.empty();
        }
        List<InventoryItem> ingredients = new ArrayList<>();
        ingredients.addAll(wood.subList(0, 2));
        ingredients.add(treasure.isEmpty() ? keys.get(0) : treasure.get(0));
        return Optional.of(ingredients);
    }

    @Override
    public InventoryItem create(EntityFactory factory) {
        return factory.buildShield();
    }
}
