package dungeonmania.goals;

import dungeonmania.Game;

public class TreasureGoal extends Goal {
    private int target;

    public TreasureGoal(int target) {
        this.target = target;
    }

    @Override
    protected boolean isSatisfied(Game game) {
        return game.getCollectedTreasureCount() >= target;
    }

    @Override
    protected String describe(Game game) {
        return ":treasure";
    }
}
