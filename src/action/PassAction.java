
package action;

import character.GameCharacter;
import exception.GameException;
import exception.InvalidTargetException;
import game.Game;

// owner: Role 5 (attacking and defending)
// Pass: does nothing and ends the turn.
public class PassAction implements Action {

    @Override
    public String execute(Game game, GameCharacter actor)
            throws GameException {

        // Check that the game and actor exist.
        if (game == null || actor == null) {
            throw new InvalidTargetException(
                "Invalid game or character."
            );
        }

        // Check that the actor is alive.
        if (actor.isEliminated()) {
            throw new InvalidTargetException(
                "An eliminated character cannot pass."
            );
        }

        return actor.getName() + " passes.";
    }

    @Override
    public String getName() {
        return "Pass";
    }
}