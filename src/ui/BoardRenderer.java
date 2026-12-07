package ui;

import action.AttackAction;
import board.Battlefield;
import board.MovementValidator;
import board.Position;
import character.Archer;
import character.GameCharacter;
import character.Mage;
import game.Game;
import game.Player;
import item.Item;
import java.util.ArrayList;

//owner: Role 8 (console ui)
//turns the battlefield into text: W A M for p1, w a m for p2, X for obstacles, . for empty
public class BoardRenderer{

    //fields
    private static final String GAP = "     "; //space between the board and the status panel
    private MovementValidator validator = new MovementValidator();

    //the 8x8 grid with letters and numbers on all four sides
    public String render(Battlefield field){
        return render(field, null, null);
    }

    //same grid, plus a * on every square the mover can reach this turn (mover can be null)
    //asks MovementValidator, so the ui never works out the move rules itself
    public String render(Battlefield field, GameCharacter mover){
        return render(field, mover, null);
    }

    //labels only on the side of whoever's turn it is, in their team color:
    //player 1 (blue) gets top + right, player 2 (red) gets left + bottom
    //the board never moves, but each player counts rows from their own side (see rowNumber)
    //viewer null puts labels on all four sides, numbered like player 1
    public String render(Battlefield field, GameCharacter mover, Player viewer){
        return render(field, mover, null, viewer);
    }

    //attacker (can be null) shows its attack range: + on empty squares it could hit, enemies it can hit highlighted
    //asks AttackAction.inRange, so the range rule lives in one place
    public String render(Battlefield field, GameCharacter mover, GameCharacter attacker, Player viewer){
        boolean topRight = viewer == null || viewer.getNumber() == 1;
        boolean leftBottom = viewer == null || viewer.getNumber() == 2;
        StringBuilder sb = new StringBuilder();
        //an empty line instead of the letters, so the board doesn't jump up and down between turns
        if(topRight){
            sb.append(label(columnLetters(), viewer));
        }
        sb.append('\n');
        for(int row = 0; row < Battlefield.SIZE; row++){
            if(leftBottom){
                sb.append(label("" + rowNumber(row, viewer), viewer)).append(" |");
            }else{
                sb.append("  |");
            }
            for(int col = 0; col < Battlefield.SIZE; col++){
                Position pos = new Position(row, col);
                if(mover != null && canMoveTo(field, mover, pos)){
                    sb.append(' ').append(Colors.paint("*", Colors.GREEN));
                }else if(attacker != null && AttackAction.inRange(field, attacker, pos)){
                    sb.append(' ').append(rangeSymbol(field, attacker, pos));
                }else{
                    sb.append(' ').append(symbolAt(field, pos));
                }
            }
            sb.append(" |");
            if(topRight){
                sb.append(' ').append(label("" + rowNumber(row, viewer), viewer));
            }
            sb.append('\n');
        }
        if(leftBottom){
            sb.append(label(columnLetters(), viewer));
        }
        sb.append('\n');
        return sb.toString();
    }

    //a square inside the attack range: + when empty, an enemy gets highlighted, an ally stays as it is
    private String rangeSymbol(Battlefield field, GameCharacter attacker, Position pos){
        GameCharacter c = field.getCharacterAt(pos);
        if(c == null){
            return Colors.paint("+", Colors.CYAN);
        }
        if(c.getOwner() != attacker.getOwner()){
            return Colors.paint(symbolAt(field, pos), Colors.INVERSE);
        }
        return symbolAt(field, pos);
    }

    //row/col labels in the viewer's team color (plain when there's no viewer)
    private String label(String text, Player viewer){
        if(viewer == null){
            return text;
        }
        return Colors.team(viewer, text);
    }

    //turn number, whose turn it is, and every character's hp, items and special status
    public String renderStatus(Game game){
        StringBuilder sb = new StringBuilder();
        sb.append("Turn ").append(game.getTurnNumber()).append(" - ");
        if(game.isGameOver()){
            sb.append("game over\n");
        }else{
            Player current = game.getCurrentPlayer();
            sb.append(Colors.paint(Colors.team(current, current.getName()), Colors.BOLD)).append("'s move\n");
        }
        sb.append('\n');
        //squares in the status panel use the numbering of whoever's turn it is
        Player viewer = game.getCurrentPlayer();
        sb.append(playerStatus(game.getPlayer1(), viewer));
        sb.append(playerStatus(game.getPlayer2(), viewer));
        return sb.toString();
    }

    //board on the left, status panel on the right, so you see everything at once
    public String renderScreen(Game game){
        return renderScreen(game, null);
    }

    //same, with the mover's reachable squares marked * on the board
    public String renderScreen(Game game, GameCharacter mover){
        return renderScreen(game, mover, null);
    }

    //same, with the attacker's range marked too (see render)
    public String renderScreen(Game game, GameCharacter mover, GameCharacter attacker){
        String[] left = render(game.getBattlefield(), mover, attacker, game.getCurrentPlayer()).split("\n");
        String[] right = renderStatus(game).split("\n");
        //full board width with every label, so the status panel stays put whichever side the labels are on
        int width = 3 + 2 * Battlefield.SIZE + 4;
        for(int i = 0; i < left.length; i++){
            width = Math.max(width, Colors.visibleLength(left[i]));
        }
        StringBuilder sb = new StringBuilder();
        int lines = Math.max(left.length, right.length);
        for(int i = 0; i < lines; i++){
            String l = "";
            if(i < left.length){
                l = left[i];
            }
            if(i < right.length){
                sb.append(pad(l, width)).append(GAP).append(right[i]);
            }else{
                sb.append(l);
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    //W A M for player 1, w a m for player 2
    public static char letterFor(GameCharacter c){
        if(c.getOwner().getNumber() == 2){
            return Character.toLowerCase(c.getLetter());
        }
        return c.getLetter();
    }

    //chess style square name for whoever is looking: col 0 is A, and the row number counts from their own side
    //player 1 (top): row 0 is 1, so Position(2,3) is "D3". player 2 (bottom): row 7 is 1, so Position(2,3) is "D6"
    //written here so the ui doesn't depend on Position.toString
    public static String where(Position pos, Player viewer){
        if(pos == null){
            return "--";
        }
        return "" + (char) ('A' + pos.getCol()) + rowNumber(pos.getRow(), viewer);
    }

    //the row number a player sees for a board row: player 1 counts down from the top, player 2 up from the bottom
    //viewer null counts like player 1
    public static int rowNumber(int row, Player viewer){
        if(viewer != null && viewer.getNumber() == 2){
            return Battlefield.SIZE - row;
        }
        return row + 1;
    }

    //the other way round: the board row for a number the player typed (rowIndex(rowNumber(r, p), p) == r)
    public static int rowIndex(int number, Player viewer){
        if(viewer != null && viewer.getNumber() == 2){
            return Battlefield.SIZE - number;
        }
        return number - 1;
    }

    //"A B C ... H", lined up with the squares (no newline, render adds it)
    private String columnLetters(){
        StringBuilder sb = new StringBuilder("   ");
        for(int col = 0; col < Battlefield.SIZE; col++){
            sb.append(' ').append((char) ('A' + col));
        }
        return sb.toString();
    }

    //free square that the mover has a path to
    private boolean canMoveTo(Battlefield field, GameCharacter mover, Position pos){
        if(!field.isFree(pos)){
            return false;
        }
        return validator.canReach(field, mover.getPosition(), pos, mover.getMoveRange());
    }

    //one square: a character's letter in its team color, X for an obstacle, . for empty
    private String symbolAt(Battlefield field, Position pos){
        if(field.isObstacle(pos)){
            return Colors.paint("X", Colors.YELLOW);
        }
        GameCharacter c = field.getCharacterAt(pos);
        if(c == null){
            return Colors.paint(".", Colors.GRAY);
        }
        return Colors.paint(Colors.team(c.getOwner(), "" + letterFor(c)), Colors.BOLD);
    }

    //one block per player, eliminated characters stay in the list so you can see who's gone
    private String playerStatus(Player p, Player viewer){
        StringBuilder sb = new StringBuilder();
        sb.append(Colors.paint(Colors.team(p, p.getName()), Colors.BOLD)).append('\n');
        ArrayList<GameCharacter> all = p.getCharacters();
        for(int i = 0; i < all.size(); i++){
            sb.append("  ").append(characterLine(all.get(i), viewer)).append('\n');
        }
        return sb.toString();
    }

    //e.g. "W Warrior A1 HP 100/100  Health Potion  [Shield up]"
    private String characterLine(GameCharacter c, Player viewer){
        StringBuilder sb = new StringBuilder();
        String name = pad(letterFor(c) + " " + c.getType(), 9);
        if(c.isEliminated()){
            return Colors.paint(name + " eliminated", Colors.GRAY);
        }
        sb.append(Colors.team(c.getOwner(), name)).append(' ');
        sb.append(pad(where(c.getPosition(), viewer), 2));
        sb.append(" HP ").append(Colors.hp(c, pad(c.getHp() + "/" + c.getMaxHp(), 7)));
        sb.append(' ').append(itemList(c));
        String extra = specialStatus(c);
        if(extra.length() > 0){
            sb.append("  ").append(Colors.paint("[" + extra + "]", Colors.CYAN));
        }
        return sb.toString();
    }

    //item names, repeats counted ("Health Potion x2"), or "no items"
    private String itemList(GameCharacter c){
        ArrayList<Item> items = c.getInventory().getItems();
        if(items.size() == 0){
            return "no items";
        }
        ArrayList<String> names = new ArrayList<String>();
        ArrayList<Integer> counts = new ArrayList<Integer>();
        for(int i = 0; i < items.size(); i++){
            String name = items.get(i).getName();
            int at = names.indexOf(name);
            if(at == -1){
                names.add(name);
                counts.add(1);
            }else{
                counts.set(at, counts.get(at) + 1);
            }
        }
        String text = "";
        for(int i = 0; i < names.size(); i++){
            if(i > 0){
                text += ", ";
            }
            text += names.get(i);
            if(counts.get(i) > 1){
                text += " x" + counts.get(i);
            }
        }
        return text;
    }

    //shield/defend, archer cooldown, mage heals left. just reads getters, no rules here
    private String specialStatus(GameCharacter c){
        String text = "";
        if(c.isShielded()){
            text = addPart(text, "Shield up");
        }
        if(c.isDefending()){
            text = addPart(text, "Defending");
        }
        if(c instanceof Archer){
            int cd = ((Archer) c).getCooldown();
            if(cd > 0){
                text = addPart(text, "Power Shot in " + cd);
            }else{
                text = addPart(text, "Power Shot ready");
            }
        }
        if(c instanceof Mage){
            text = addPart(text, "Heals left: " + ((Mage) c).getHealsLeft());
        }
        return text;
    }

    private String addPart(String text, String part){
        if(text.length() == 0){
            return part;
        }
        return text + ", " + part;
    }

    //adds spaces on the right so the columns line up
    private String pad(String s, int width){
        String out = s;
        int length = Colors.visibleLength(out);
        while(length < width){
            out += " ";
            length++;
        }
        return out;
    }
}
