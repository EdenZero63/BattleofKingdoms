package action;

import board.Battlefield;
import board.Position;
import character.GameCharacter;
import exception.GameException;
import exception.InvalidTargetException;
import game.Game;

// owner: Role 5 (attacking and defending)
// Handles a character attacking an enemy in a straight line.
public class AttackAction implements Action {

    // Fields
    private GameCharacter target; // the enemy picked in the menu

    // Constructor
    public AttackAction(GameCharacter target) {
        this.target = target;
    }

    // True when the attacker could hit something standing on this square:
    // same row or column, 1 to getAttackRange() squares away, nothing in between, not an obstacle.
    // The ui uses this to show the attack range. execute() runs the same checks, with a message for each one.
    public static boolean inRange(Battlefield field, GameCharacter attacker, Position square) {
        Position from = attacker.getPosition();
        if (from == null || !field.isInside(square) || field.isObstacle(square) || from.equals(square)) {
            return false;
        }
        if (!from.isInLineWith(square) || from.distanceTo(square) > attacker.getAttackRange()) {
            return false;
        }
        return field.isLineClear(from, square);
    }

    @Override
    public String execute(Game game, GameCharacter actor)
            throws GameException {

        // Check that the game and characters exist.
        if (game == null || actor == null) {
            throw new InvalidTargetException(
                "Invalid attacker or game."
            );
        }

        // The attacker must be alive.
        if (actor.isEliminated()) {
            throw new InvalidTargetException(
                "The attacker has been eliminated."
            );
        }

        // The target must exist.
        if (target == null) {
            throw new InvalidTargetException(
                "No target found."
            );
        }

        // A character cannot attack itself.
        if (actor == target) {
            throw new InvalidTargetException(
                "A character cannot attack itself."
            );
        }

        // The target must be alive.
        if (target.isEliminated()) {
            throw new InvalidTargetException(
                "The target has been eliminated."
            );
        }

        // Characters on the same team cannot attack each other.
        if (actor.getOwner() == target.getOwner()) {
            throw new InvalidTargetException(
                "You cannot attack an ally."
            );
        }

        Position attackerPosition = actor.getPosition();
        Position targetPosition = target.getPosition();

        if (attackerPosition == null || targetPosition == null) {
            throw new InvalidTargetException(
                "Invalid character position."
            );
        }

        // Attacks must be in the same row or column.
        if (!attackerPosition.isInLineWith(targetPosition)) {
            throw new InvalidTargetException(
                "Target must be in a straight line."
            );
        }

        // Calculate Manhattan distance directly.
        int rowDistance = Math.abs(
            attackerPosition.getRow() - targetPosition.getRow()
        );

        int colDistance = Math.abs(
            attackerPosition.getCol() - targetPosition.getCol()
        );

        int distance = rowDistance + colDistance;

        // Check the attacker's attack range.
        if (distance > actor.getAttackRange()) {
            throw new InvalidTargetException(
                "Target is outside attack range."
            );
        }

        // Check that no obstacles or characters block the attack.
        if (!game.getBattlefield().isLineClear(
                attackerPosition, targetPosition)) {

            throw new InvalidTargetException(
                "The attack path is blocked."
            );
        }

        // Apply damage. Defend or Shield can lower it, so report the HP actually lost.
        int before = target.getHp();
        target.takeDamage(actor.getAttack());
        int dealt = before - target.getHp();

        return actor.getName() + " attacked "
                + target.getName() + " for "
                + dealt + " damage.";
    }

    @Override
    public String getName() {
        return "Attack";
    }
}