package dungeonmania.goals;

import dungeonmania.Game;

/**
 * A goal that must be achieved to win the game. Goals form a tree: simple goals are leaves, and AND / OR goals combine
 * other goals.
 */
public abstract class Goal {
    /**
     * @return true if the goal has been achieved, false otherwise
     */
    public boolean achieved(Game game) {
        if (game.getPlayer() == null)
            return false;
        return isSatisfied(game);
    }

    /**
     * @return the part of the goal that is still left to achieve, or an empty string if it has been achieved
     */
    public String toString(Game game) {
        if (achieved(game))
            return "";
        return describe(game);
    }

    /** Whether the goal's own condition holds. Only called when the game has a player. */
    protected abstract boolean isSatisfied(Game game);

    /** Describes this goal as it should be shown while it is still unachieved. */
    protected abstract String describe(Game game);
}
