import action.AttackAction;
import action.PassAction;
import board.Battlefield;
import board.Position;
import character.Archer;
import character.Mage;
import character.Warrior;
import exception.GameException;
import game.Game;
import game.Player;
import game.Setup;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import ui.BoardRenderer;
import ui.ConsoleUI;
import ui.InputHelper;

//spec 14: game flow: alternating turns, invalid-action retry, victory and termination (Roles 7, 8)
public class GameFlowTest{

    public static void run(){
        Check.section("Game flow");
        turns();
        victory();
        consoleBadInput();
        consoleRetryDoesNotUseTurn();
        consoleVictory();
        rowNumbersPerPlayer();
    }

    private static void turns(){
        Game game = Setup.createDefault();
        Player p1 = game.getPlayer1();
        Player p2 = game.getPlayer2();
        Warrior w1 = (Warrior) game.getBattlefield().getCharacterAt(new Position(0, 0));
        Warrior w2 = (Warrior) game.getBattlefield().getCharacterAt(new Position(7, 5));

        Check.threw("player 1 can't use player 2's characters", Check.tryAction(game, w2, new PassAction()), GameException.class);
        Check.isTrue("a refused action doesn't end the turn", game.getCurrentPlayer() == p1 && game.getTurnNumber() == 1);

        game.endTurn();
        Check.isTrue("then it's player 2's turn", game.getCurrentPlayer() == p2);
        Check.equal("turn number goes up", 2, game.getTurnNumber());
        Check.threw("player 2 can't use player 1's characters", Check.tryAction(game, w1, new PassAction()), GameException.class);
        game.endTurn();
        Check.isTrue("and back to player 1", game.getCurrentPlayer() == p1 && game.getTurnNumber() == 3);
    }

    private static void victory(){
        Battlefield field = new Battlefield();
        Player p1 = new Player("Player 1", 1);
        Player p2 = new Player("Player 2", 2);
        Mage m1 = new Mage("Mage", p1);
        Mage last = new Mage("Last", p2);
        p1.addCharacter(m1);
        p2.addCharacter(last);
        Check.place(field, m1, 3, 3);
        Check.place(field, last, 3, 4);
        Game game = Check.emptyGame(field, p1, p2);
        last.takeDamage(40); //20 left, one hit

        Check.tryAction(game, m1, new AttackAction(last));
        Check.isTrue("not over until the turn ends", !game.isGameOver());
        game.endTurn();
        Check.isTrue("player 1 wins when player 2 has nobody left", game.isGameOver() && game.getWinner() == p1);
        Check.isTrue("the turn doesn't pass to the loser", game.getCurrentPlayer() == p1);
    }

    //text where a number goes, numbers out of range, bad squares: the game asks again and never crashes
    private static void consoleBadInput(){
        String typed = "abc\n9\n-1\n1\n"  //pick a character: text, too big, negative, then the warrior
            + "Z9\nA0\n\n"                //move: two bad squares, then stay
            + "7\nhello\n6\n"             //action: out of range, text, then pass
            + "0\nmaybe\nn\n0\ny\n";      //exit, bad y/n answer, change mind, exit for real
        String out = playConsole(Setup.createDefault(), typed);
        Check.isTrue("no color question at the start any more", !out.contains("Turn on colors"));
        Check.isTrue("text for a number asks again", out.contains("That's not a number"));
        Check.isTrue("a number out of range asks again", out.contains("Pick a number from"));
        Check.isTrue("the turn still finished (player 2's turn came up)", out.contains("Player 2, pick a character"));
        Check.isTrue("a bad y/n answer asks again", out.contains("Type y or n."));
        Check.isTrue("exit works and says nobody wins", out.contains("Game stopped. Nobody wins."));
        Check.isTrue("no crash", !out.contains("Exception"));
    }

    //a refused action prints why and shows the menu again, the same player keeps the turn
    private static void consoleRetryDoesNotUseTurn(){
        String typed = "1\n\n"  //warrior, stay at A1
            + "1\n1\n"          //attack the first enemy: far away, refused
            + "3\n1\n"          //use potion at full hp: refused
            + "5\n"             //defend: works, turn ends
            + "0\ny\n";
        String out = playConsole(Setup.createDefault(), typed);
        int p1Prompts = count(out, "Player 1, pick a character");
        Check.isTrue("refused attack prints why", out.contains("Can't do that: Target must be in a straight line")
            || out.contains("Can't do that: Target is outside attack range"));
        Check.isTrue("refused potion prints why", out.contains("Can't do that: Already at full health"));
        Check.isTrue("the action menu explains the attack range", out.contains("= attack range: right next to it"));
        Check.isTrue("the attack list marks far enemies out of range", out.contains("[out of range]"));
        Check.isTrue("defend went through after the refusals", out.contains("is defending"));
        Check.equal("player 1 picked a character only once (the refusals didn't end the turn)", 1, p1Prompts);
        Check.isTrue("then player 2's turn", out.contains("Player 2, pick a character"));
    }

    //the console announces the elimination and the winner, then stops
    private static void consoleVictory(){
        Battlefield field = new Battlefield();
        Player p1 = new Player("Player 1", 1);
        Player p2 = new Player("Player 2", 2);
        Archer a = new Archer("Archer", p1);
        Mage last = new Mage("Mage", p2);
        p1.addCharacter(a);
        p2.addCharacter(last);
        Check.place(field, a, 0, 0);
        Check.place(field, last, 0, 3);
        last.takeDamage(45); //15 left
        String typed = "1\n\n1\n1\n"; //archer, stay, attack the mage
        String out = playConsole(new Game(field, p1, p2), typed);
        Check.isTrue("elimination is announced", out.contains("Player 2's Mage has been eliminated!"));
        Check.isTrue("winner is announced", out.contains("Player 1 wins!"));
        Check.isTrue("game ended on its own (no input left over, no 'No more input')", !out.contains("No more input"));
    }

    //the board never moves, but each player counts rows from their own side: blue from the top, red from the bottom
    private static void rowNumbersPerPlayer(){
        Game game = Setup.createDefault();
        Player blue = game.getPlayer1();
        Player red = game.getPlayer2();
        Position redWarrior = new Position(7, 5);
        Check.isTrue("blue sees the red warrior at F8", BoardRenderer.where(redWarrior, blue).equals("F8"));
        Check.isTrue("red sees its own warrior at F1", BoardRenderer.where(redWarrior, red).equals("F1"));
        Check.isTrue("obstacle (2,3) is D3 for blue and D6 for red",
            BoardRenderer.where(new Position(2, 3), blue).equals("D3") && BoardRenderer.where(new Position(2, 3), red).equals("D6"));
        boolean roundTrip = true;
        for(int row = 0; row < Battlefield.SIZE; row++){
            roundTrip = roundTrip && BoardRenderer.rowIndex(BoardRenderer.rowNumber(row, blue), blue) == row
                && BoardRenderer.rowIndex(BoardRenderer.rowNumber(row, red), red) == row;
        }
        Check.isTrue("typing a square back gives the same row for both players", roundTrip);

        //blue passes, red moves its warrior to F3 in red's numbering = 2 rows up from the bottom = row 5
        String typed = "1\n\n6\n"      //blue: warrior, stay, pass
            + "1\nF3\n6\n"              //red: warrior, move to F3, pass
            + "0\ny\n";
        Warrior w2 = (Warrior) game.getBattlefield().getCharacterAt(redWarrior);
        String out = playConsole(game, typed);
        Check.isTrue("red is told its warrior is at F1", out.contains("w Warrior is at F1"));
        Check.isTrue("red typing F3 moves 2 rows up from red's side, to (5,5)", w2.getPosition().equals(new Position(5, 5)));
        Check.isTrue("and the message uses red's numbering", out.contains("w Warrior moved to F3."));
    }

    //runs the real console ui with typed input and returns everything it printed
    private static String playConsole(Game game, String typed){
        PrintStream realOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
        try{
            ConsoleUI ui = new ConsoleUI(game, new InputHelper(new Scanner(typed)));
            ui.run();
        }catch(RuntimeException e){
            System.out.println("Exception: " + e);
        }finally{
            System.setOut(realOut);
        }
        return captured.toString();
    }

    private static int count(String text, String part){
        int n = 0;
        int i = text.indexOf(part);
        while(i >= 0){
            n++;
            i = text.indexOf(part, i + 1);
        }
        return n;
    }
}
