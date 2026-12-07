package action;

import character.GameCharacter;
import exception.GameException;
import exception.AbilityUnavailableException;
import exception.InvalidTargetException;
import game.Game;

// owner: Role 5 (attacking and defending)
// Uses the character's special ability through polymorphism.
public class SpecialAction implements Action {

    // Fields
    private GameCharacter target; // null for the Warrior's shield

    // Constructor
    public SpecialAction(GameCharacter target) {
        this.target = target;
    }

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
                "An eliminated character cannot use a special ability."
            );
        }

        // Check whether the character can use its special ability.
        if (!actor.canUseSpecial()) {
            throw new AbilityUnavailableException(
                "Special ability is currently unavailable."
            );
        }

        // Execute the character's specific special ability.
        return actor.useSpecial(game, target);
    }

    @Override
    public String getName() {
        return "Special Ability";
    }
}
