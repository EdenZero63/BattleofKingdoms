import board.Battlefield;
import board.MovementValidator;
import board.Position;
import character.Archer;
import character.Mage;
import character.Warrior;
import exception.InvalidMoveException;
import game.Game;
import game.Player;
import game.Setup;

//spec 14: movement: valid and invalid moves, boundaries, obstacles and occupied squares (Role 1)
public class MovementTest{

    public static void run(){
        Check.section("Movement");

        //position math
        Position a = new Position(2, 3);
        Check.isTrue("equal positions are equal and hash the same",
            a.equals(new Position(2, 3)) && a.hashCode() == new Position(2, 3).hashCode() && !a.equals(new Position(3, 2)));
        Check.equal("distance (0,0) to (3,4) has no diagonals", 7, new Position(0, 0).distanceTo(new Position(3, 4)));
        Check.isTrue("same row or column is in line, diagonal is not",
            a.isInLineWith(new Position(2, 7)) && a.isInLineWith(new Position(6, 3)) && !a.isInLineWith(new Position(3, 4)));

        //valid moves on the real start board
        Game game = Setup.createDefault();
        Battlefield field = game.getBattlefield();
        Warrior w1 = (Warrior) field.getCharacterAt(new Position(0, 0));
        Check.threw("can't end on an occupied square (archer at (0,1))", Check.tryMove(game, w1, new Position(0, 1)), InvalidMoveException.class);
        Check.isTrue("warrior moves 2 down (A1 to A3)", Check.tryMove(game, w1, new Position(2, 0)) == null);
        Check.isTrue("board updated: old square empty, new square has the warrior",
            field.getCharacterAt(new Position(0, 0)) == null && field.getCharacterAt(new Position(2, 0)) == w1
            && w1.getPosition().equals(new Position(2, 0)));

        //invalid moves, each one throws and changes nothing
        Check.threw("can't move off the board", Check.tryMove(game, w1, new Position(-1, 0)), InvalidMoveException.class);
        Check.threw("can't end on an obstacle", Check.tryMove(game, w1, new Position(2, 3)), InvalidMoveException.class);
        Check.threw("can't move further than the move range", Check.tryMove(game, w1, new Position(5, 0)), InvalidMoveException.class);
        Check.threw("no diagonal steps: (3,1) is only 1 square diagonally but 2 steps, (4,2) is 4 steps: too far",
            Check.tryMove(game, w1, new Position(4, 2)), InvalidMoveException.class);
        Check.isTrue("(3,1) diagonal neighbour is reachable in 2 steps (down then right)",
            new MovementValidator().canReach(field, w1.getPosition(), new Position(3, 1), 2));
        Check.isTrue("failed moves left the warrior where it was", w1.getPosition().equals(new Position(2, 0)));

        //only the current player's characters can move
        Archer a2 = (Archer) field.getCharacterAt(new Position(7, 6));
        Check.threw("player 1 can't move player 2's archer", Check.tryMove(game, a2, new Position(6, 6)), InvalidMoveException.class);

        //BFS paths: around obstacles and characters
        MovementValidator v = new MovementValidator();
        Battlefield empty = new Battlefield();
        empty.addObstacle(new Position(2, 3));
        Check.isTrue("(2,2) to (2,4) goes around the obstacle: not in 2 steps",
            !v.canReach(empty, new Position(2, 2), new Position(2, 4), 2));
        Check.isTrue("(2,2) to (2,4) goes around the obstacle: yes in 4 steps",
            v.canReach(empty, new Position(2, 2), new Position(2, 4), 4));

        //can't pass through characters: a mage in a 1-wide corridor
        Battlefield corridor = new Battlefield();
        Player p1 = new Player("P1", 1);
        Player p2 = new Player("P2", 2);
        Mage blocker = new Mage("Blocker", p2);
        Check.place(corridor, blocker, 0, 1);
        corridor.addObstacle(new Position(1, 0));
        corridor.addObstacle(new Position(1, 1));
        Check.isTrue("(0,0) is boxed in by a character and obstacles: can't reach (0,2)",
            !v.canReach(corridor, new Position(0, 0), new Position(0, 2), 3));

        //the ui's "stay" choice never calls moveCharacter, but typing your own square is refused clearly
        Check.threw("moving onto your own square is refused (press Enter to stay)",
            Check.tryMove(game, w1, new Position(2, 0)), InvalidMoveException.class);

        //off-map lookups never crash
        Check.isTrue("off-map squares are not free and have nobody on them",
            !field.isFree(new Position(9, 9)) && field.getCharacterAt(new Position(-1, 0)) == null && !field.isObstacle(new Position(8, 8)));
    }
}
