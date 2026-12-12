package dungeonmania.goals;

import dungeonmania.Game;
import dungeonmania.entities.Switch;

public class BouldersGoal extends Goal {
    @Override
    protected boolean isSatisfied(Game game) {
        return game.getMap().getEntities(Switch.class).stream().allMatch(s -> s.isActivated());
    }

    @Override
    protected String describe(Game game) {
        return ":boulders";
    }
}
