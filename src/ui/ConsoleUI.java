package ui;

import action.Action;
import action.AttackAction;
import action.DefendAction;
import action.PassAction;
import action.SpecialAction;
import board.Position;
import character.GameCharacter;
import exception.GameException;
import exception.InvalidMoveException;
import game.Game;
import game.Player;
import item.Item;
import item.TransferAction;
import item.UsePotionAction;
import java.util.ArrayList;
import java.util.NoSuchElementException;

//owner: Role 8 (console ui)
//the main loop: show the board, pick a character, move, pick an action, repeat
//only shows stuff and passes choices to Game, no game rules in here
public class ConsoleUI{

    //fields
    private Game game;
    private InputHelper input;
    private BoardRenderer renderer;
    private String lastTurn = ""; //what happened last turn, shown at the top of the next screen
    private String notice = ""; //one message under the board (error or "moved to B3"), cleared once shown

    //constructors, the second one lets tests feed in fake typing
    public ConsoleUI(Game game){
        this(game, new InputHelper());
    }

    public ConsoleUI(Game game, InputHelper input){
        this.game = game;
        this.input = input;
        this.renderer = new BoardRenderer();
    }

    //runs until someone wins or a player picks exit
    public void run(){
        try{
            System.out.println("=== Battle for the Kingdom ===");
            System.out.println("Knock out all 3 of the other player's characters to win.");
            //off unless they say yes, some consoles show the color codes as junk
            Colors.setOn(input.readYesNo("Turn on colors and screen clearing? (y/n) "));
            while(!game.isGameOver()){
                showScreen(null);
                GameCharacter c = pickCharacter();
                if(c == null){
                    if(input.readYesNo("Really quit? (y/n) ")){
                        System.out.println("Game stopped. Nobody wins.");
                        return;
                    }
                    continue;
                }
                askMove(c);
                doAction(c);
                game.endTurn();
            }
            showScreen(null);
            System.out.println();
            Player winner = game.getWinner();
            System.out.println(Colors.paint(Colors.team(winner, "*** " + winner.getName() + " wins! ***"), Colors.BOLD));
        }catch(NoSuchElementException e){
            //input ran out, stop instead of crashing
            System.out.println();
            System.out.println("No more input, game stopped.");
        }finally{
            input.close();
        }
    }

    //fresh screen: last turn's result, the board with the status panel, then the notice if there is one
    //mover is null except during the move step, where its reachable squares get a *
    private void showScreen(GameCharacter mover){
        showScreen(mover, null);
    }

    //attacker is set on the action menu, so its attack range shows before they pick (+ and highlighted enemies)
    private void showScreen(GameCharacter mover, GameCharacter attacker){
        System.out.print(Colors.clearScreen());
        if(lastTurn.length() > 0){
            System.out.println(Colors.paint("Last turn: " + lastTurn, Colors.YELLOW));
            System.out.println();
        }
        System.out.print(renderer.renderScreen(game, mover, attacker));
        if(notice.length() > 0){
            System.out.println();
            System.out.println(notice);
            notice = "";
        }
    }

    //lists the current player's alive characters and returns the one they pick
    //null means they picked exit
    private GameCharacter pickCharacter(){
        Player p = game.getCurrentPlayer();
        ArrayList<GameCharacter> alive = p.getAliveCharacters();
        System.out.println();
        System.out.println(Colors.team(p, p.getName()) + ", pick a character:");
        for(int i = 0; i < alive.size(); i++){
            GameCharacter c = alive.get(i);
            System.out.println("  " + (i + 1) + ") " + Colors.team(p, BoardRenderer.letterFor(c) + " " + c.getType()));
        }
        System.out.println("  0) Exit game");
        int choice = input.readInt("> ", 0, alive.size());
        if(choice == 0){
            return null;
        }
        return alive.get(choice - 1);
    }

    //shows where c can go (*), asks for a square or enter to stay, calls game.moveCharacter
    //retries on InvalidMoveException
    private void askMove(GameCharacter c){
        String name = Colors.team(c.getOwner(), BoardRenderer.letterFor(c) + " " + c.getType());
        showScreen(c);
        System.out.println();
        Player me = c.getOwner();
        System.out.println(name + " is at " + BoardRenderer.where(c.getPosition(), me) + " and can move up to "
            + c.getMoveRange() + " squares. " + Colors.paint("*", Colors.GREEN) + " = squares it can reach.");
        while(true){
            Position to = input.readPositionOrSkip("Move to (like B3), or press Enter to stay: ", me);
            if(to == null){
                return;
            }
            try{
                game.moveCharacter(c, to);
                notice = name + " moved to " + BoardRenderer.where(to, me) + ".";
                return;
            }catch(InvalidMoveException e){
                System.out.println(Colors.paint("Can't move there: " + e.getMessage(), Colors.RED));
            }
        }
    }

    //keeps asking for an action until one works, a failed one doesn't use up the turn
    //if they already moved, the move stays (Design.md rule table)
    private void doAction(GameCharacter c){
        while(true){
            Action action = pickAction(c);
            try{
                String result = game.performAction(c, action);
                if(result == null){
                    result = "";
                }
                lastTurn = result;
                return;
            }catch(GameException e){
                //shown under the board when the action menu comes back
                notice = Colors.paint("Can't do that: " + e.getMessage(), Colors.RED);
            }
        }
    }

    //builds the Action they picked: attack, special, potion, transfer, defend or pass
    private Action pickAction(GameCharacter c){
        while(true){
            //redraw every time so going back or a failed action doesn't stack menus up
            //the board shows c's attack range, so they can see who's hittable before picking
            showScreen(null, c);
            System.out.println();
            System.out.println(Colors.paint("+", Colors.CYAN) + " = attack range: " + rangeText(c)
                + ". Enemies you can hit are " + (Colors.isOn() ? "highlighted" : "marked [in range] in the attack list") + ".");
            System.out.println("What should " + describe(c) + " do?");
            System.out.println("  1) Attack");
            System.out.println("  2) Special: " + c.getSpecialName());
            System.out.println("  3) Use Potion");
            System.out.println("  4) Transfer Item");
            System.out.println("  5) Defend");
            System.out.println("  6) Pass");
            int choice = input.readInt("> ", 1, 6);

            if(choice == 1){
                GameCharacter target = pickFrom("Attack who?", enemiesOf(c), c);
                if(target != null){
                    return new AttackAction(target);
                }
            }else if(choice == 2){
                if(!c.specialNeedsTarget()){
                    return new SpecialAction(null);
                }
                //list everyone, the special itself checks friend vs enemy
                GameCharacter target = pickFrom(c.getSpecialName() + " on who?", everyoneAlive());
                if(target != null){
                    return new SpecialAction(target);
                }
            }else if(choice == 3){
                Item item = pickItem(c, "Use which item?");
                if(item != null){
                    return new UsePotionAction(item);
                }
            }else if(choice == 4){
                GameCharacter receiver = pickFrom("Give to who?", alliesOf(c));
                if(receiver != null){
                    Item item = pickItem(c, "Give which item?");
                    if(item != null){
                        return new TransferAction(receiver, item);
                    }
                }
            }else if(choice == 5){
                return new DefendAction();
            }else{
                return new PassAction();
            }
            //they picked back (or there was nothing to pick), show the menu again
        }
    }

    //numbered list of characters, 0 goes back, null if they went back or the list is empty
    private GameCharacter pickFrom(String title, ArrayList<GameCharacter> list){
        return pickFrom(title, list, null);
    }

    //same, and when attacker isn't null each line says if the attacker can reach it
    //they can still pick one that's out of range, the attack then says why it can't
    private GameCharacter pickFrom(String title, ArrayList<GameCharacter> list, GameCharacter attacker){
        if(list.size() == 0){
            notice = "There's nobody to pick.";
            return null;
        }
        System.out.println(title);
        for(int i = 0; i < list.size(); i++){
            GameCharacter t = list.get(i);
            String line = "  " + (i + 1) + ") " + describe(t) + "  [" + Colors.team(t.getOwner(), t.getOwner().getName()) + "]";
            if(attacker != null){
                if(AttackAction.inRange(game.getBattlefield(), attacker, t.getPosition())){
                    line += "  " + Colors.paint("[in range]", Colors.GREEN);
                }else{
                    line += "  " + Colors.paint("[out of range]", Colors.GRAY);
                }
            }
            System.out.println(line);
        }
        System.out.println("  0) Back");
        int choice = input.readInt("> ", 0, list.size());
        if(choice == 0){
            return null;
        }
        return list.get(choice - 1);
    }

    //numbered list of the character's items, null if they went back or the bag is empty
    private Item pickItem(GameCharacter c, String title){
        ArrayList<Item> items = c.getInventory().getItems();
        if(items.size() == 0){
            notice = c.getType() + " has no items.";
            return null;
        }
        System.out.println(title);
        for(int i = 0; i < items.size(); i++){
            System.out.println("  " + (i + 1) + ") " + items.get(i).getName());
        }
        System.out.println("  0) Back");
        int choice = input.readInt("> ", 0, items.size());
        if(choice == 0){
            return null;
        }
        return items.get(choice - 1);
    }

    //the other player's alive characters
    private ArrayList<GameCharacter> enemiesOf(GameCharacter c){
        return game.getOpponent(c.getOwner()).getAliveCharacters();
    }

    //your own alive characters, not counting c
    private ArrayList<GameCharacter> alliesOf(GameCharacter c){
        ArrayList<GameCharacter> list = new ArrayList<GameCharacter>();
        ArrayList<GameCharacter> alive = c.getOwner().getAliveCharacters();
        for(int i = 0; i < alive.size(); i++){
            if(alive.get(i) != c){
                list.add(alive.get(i));
            }
        }
        return list;
    }

    //current player's team first, then the other team
    private ArrayList<GameCharacter> everyoneAlive(){
        Player current = game.getCurrentPlayer();
        ArrayList<GameCharacter> list = new ArrayList<GameCharacter>(current.getAliveCharacters());
        list.addAll(game.getOpponent(current).getAliveCharacters());
        return list;
    }

    //"right next to it" for melee, "up to 3 squares in a straight line" for the archer
    private String rangeText(GameCharacter c){
        if(c.getAttackRange() == 1){
            return "right next to it (no diagonals)";
        }
        return "up to " + c.getAttackRange() + " squares in a straight line, the first thing in the way blocks it";
    }

    //e.g. "W Warrior at A1, HP 100/100"
    private String describe(GameCharacter c){
        return Colors.team(c.getOwner(), BoardRenderer.letterFor(c) + " " + c.getType()) + " at "
            + BoardRenderer.where(c.getPosition(), game.getCurrentPlayer()) + ", HP " + Colors.hp(c, c.getHp() + "/" + c.getMaxHp());
    }
}
