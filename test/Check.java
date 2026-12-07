import action.Action;
import board.Battlefield;
import board.Position;
import character.GameCharacter;
import exception.GameException;
import exception.InvalidMoveException;
import game.Game;
import game.Player;

//tiny test helper so we don't need JUnit: counts passes and failures and prints each check
public class Check{

    //fields
    private static int passed = 0;
    private static int failed = 0;

    //prints ok or FAIL for one check
    public static void isTrue(String name, boolean ok){
        if(ok){
            passed++;
            System.out.println("  ok    " + name);
        }else{
            failed++;
            System.out.println("  FAIL  " + name);
        }
    }

    public static void equal(String name, int expected, int actual){
        isTrue(name + " (expected " + expected + ", got " + actual + ")", expected == actual);
    }

    //true when e is the exception type we wanted, prints the message so the output shows what the player would see
    public static void threw(String name, Exception e, Class<?> expected){
        boolean ok = e != null && expected.isInstance(e);
        String detail = (e == null) ? "nothing thrown" : e.getClass().getSimpleName() + ": " + e.getMessage();
        isTrue(name + "  [" + detail + "]", ok);
    }

    //runs an action through Game like the ui does, returns what it threw or null if it worked
    public static GameException tryAction(Game game, GameCharacter actor, Action action){
        try{
            game.performAction(actor, action);
            return null;
        }catch(GameException e){
            return e;
        }
    }

    //same for a move
    public static InvalidMoveException tryMove(Game game, GameCharacter c, Position to){
        try{
            game.moveCharacter(c, to);
            return null;
        }catch(InvalidMoveException e){
            return e;
        }
    }

    //puts a character on an empty test board, so each test can build the exact layout it needs
    //also adds it to its player, or Game would think that player has nobody left
    public static void place(Battlefield field, GameCharacter c, int row, int col){
        if(!c.getOwner().getCharacters().contains(c)){
            c.getOwner().addCharacter(c);
        }
        try{
            field.placeCharacter(c, new Position(row, col));
        }catch(InvalidMoveException e){
            throw new IllegalStateException("test setup is wrong: " + e.getMessage());
        }
    }

    //an empty board with two players, player 1 to move
    public static Game emptyGame(Battlefield field, Player p1, Player p2){
        return new Game(field, p1, p2);
    }

    public static void section(String title){
        System.out.println();
        System.out.println("== " + title);
    }

    //getters
    public static int getPassed(){
        return passed;
    }

    public static int getFailed(){
        return failed;
    }
}
