package dungeonmania.goals;

import dungeonmania.Game;

public class AndGoal extends CompositeGoal {
    public AndGoal(Goal goal1, Goal goal2) {
        super("AND", goal1, goal2);
    }

    @Override
    protected boolean isSatisfied(Game game) {
        return getGoal1().achieved(game) && getGoal2().achieved(game);
    }
}
