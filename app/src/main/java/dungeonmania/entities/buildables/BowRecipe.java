package dungeonmania.entities.buildables;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dungeonmania.entities.EntityFactory;
import dungeonmania.entities.collectables.Arrow;
import dungeonmania.entities.collectables.Wood;
import dungeonmania.entities.inventory.Inventory;
import dungeonmania.entities.inventory.InventoryItem;

/**
 * A bow is crafted from 1 wood and 3 arrows.
 */
public class BowRecipe implements Recipe {
    @Override
    public String getName() {
        return "bow";
    }

    @Override
    public Optional<List<InventoryItem>> findIngredients(Inventory inventory) {
        List<Wood> wood = inventory.getEntities(Wood.class);
        List<Arrow> arrows = inventory.getEntities(Arrow.class);
        if (wood.size() < 1 || arrows.size() < 3) {
            return Optional.empty();
        }
        List<InventoryItem> ingredients = new ArrayList<>();
        ingredients.add(wood.get(0));
        ingredients.addAll(arrows.subList(0, 3));
        return Optional.of(ingredients);
    }

    @Override
    public InventoryItem create(EntityFactory factory) {
        return factory.buildBow();
    }
}
