package dungeonmania.goals;

import dungeonmania.Game;

/**
 * A goal made up of two sub-goals, combined with a logical operator.
 */
public abstract class CompositeGoal extends Goal {
    private Goal goal1;
    private Goal goal2;
    private String operator;

    public CompositeGoal(String operator, Goal goal1, Goal goal2) {
        this.operator = operator;
        this.goal1 = goal1;
        this.goal2 = goal2;
    }

    protected Goal getGoal1() {
        return goal1;
    }

    protected Goal getGoal2() {
        return goal2;
    }

    @Override
    protected String describe(Game game) {
        return "(" + goal1.toString(game) + " " + operator + " " + goal2.toString(game) + ")";
    }
}
