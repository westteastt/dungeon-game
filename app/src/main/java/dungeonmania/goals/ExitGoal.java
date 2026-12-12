package dungeonmania.goals;

import java.util.List;

import dungeonmania.Game;
import dungeonmania.entities.Entity;
import dungeonmania.entities.Exit;
import dungeonmania.util.Position;

public class ExitGoal extends Goal {
    @Override
    protected boolean isSatisfied(Game game) {
        Position pos = game.getPlayer().getPosition();
        List<Exit> exits = game.getMap().getEntities(Exit.class);
        if (exits == null || exits.isEmpty())
            return false;
        return exits.stream().map(Entity::getPosition).anyMatch(pos::equals);
    }

    @Override
    protected String describe(Game game) {
        return ":exit";
    }
}
