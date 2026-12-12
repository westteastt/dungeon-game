package dungeonmania.goals;

import dungeonmania.Game;

public class OrGoal extends CompositeGoal {
    public OrGoal(Goal goal1, Goal goal2) {
        super("OR", goal1, goal2);
    }

    @Override
    protected boolean isSatisfied(Game game) {
        return getGoal1().achieved(game) || getGoal2().achieved(game);
    }
}
