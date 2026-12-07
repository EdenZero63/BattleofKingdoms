package action;

import character.GameCharacter;
import exception.GameException;
import exception.InvalidTargetException;
import game.Game;

// owner: Role 5 (attacking and defending)
// Defend: reduces the next hit by 25%.
// Cannot stack with the Warrior's shield.
public class DefendAction implements Action {

    @Override
    public String execute(Game game, GameCharacter actor)
            throws GameException {

        // Check that the actor exists.
        if (game == null || actor == null) {
            throw new InvalidTargetException(
                "Invalid game or character."
            );
        }

        // The actor must be alive.
        if (actor.isEliminated()) {
            throw new InvalidTargetException(
                "An eliminated character cannot defend."
            );
        }

        // Activate the character's defense.
        actor.defend();

        return actor.getName() + " is defending. "
                + "The next hit will be reduced by 25%.";
    }

    @Override
    public String getName() {
        return "Defend";
    }
}