package ui;

import character.GameCharacter;
import game.Player;

//owner: Role 8 (console ui)
//optional ansi colors and screen clearing, off by default because some consoles print the codes as junk
//everything goes through paint(), so with colors off you get the plain text back
public class Colors{

    //fields
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String RED = "\u001B[91m";
    public static final String GREEN = "\u001B[92m";
    public static final String YELLOW = "\u001B[93m";
    public static final String BLUE = "\u001B[94m";
    public static final String CYAN = "\u001B[96m";
    public static final String GRAY = "\u001B[90m";
    public static final String INVERSE = "\u001B[7m"; //swaps text and background, used to highlight enemies in range
    private static boolean on = false;

    //wraps text in a color, or leaves it alone when colors are off
    public static String paint(String text, String color){
        if(!on){
            return text;
        }
        return color + text + RESET;
    }

    //player 1 is blue, player 2 is red
    public static String teamColor(Player p){
        if(p.getNumber() == 2){
            return RED;
        }
        return BLUE;
    }

    public static String team(Player p, String text){
        return paint(text, teamColor(p));
    }

    //green above half, yellow down to a quarter, red below that
    public static String hp(GameCharacter c, String text){
        int percent = c.getHp() * 100 / c.getMaxHp();
        if(percent > 50){
            return paint(text, GREEN);
        }
        if(percent >= 25){
            return paint(text, YELLOW);
        }
        return paint(text, RED);
    }

    //wipes the console so only the current turn shows
    //without ansi we can't really clear, so blank lines push the old stuff up instead
    public static String clearScreen(){
        if(on){
            return "\u001B[H\u001B[2J\u001B[3J";
        }
        String lines = "";
        for(int i = 0; i < 40; i++){
            lines += "\n";
        }
        return lines;
    }

    //how many characters actually show up on screen, the color codes don't count
    public static int visibleLength(String s){
        int count = 0;
        int i = 0;
        while(i < s.length()){
            if(s.charAt(i) == '\u001B'){
                //skip ahead to the 'm' that ends the code
                while(i < s.length() && s.charAt(i) != 'm'){
                    i++;
                }
            }else{
                count++;
            }
            i++;
        }
        return count;
    }

    //picked automatically at startup: on in a real terminal, off when the output goes to a file or pipe
    //(System.console() is null then, and the codes would show up as junk) or when NO_COLOR is set
    public static boolean terminalSupportsColor(){
        return System.console() != null && System.getenv("NO_COLOR") == null;
    }

    //getters
    public static boolean isOn(){
        return on;
    }

    //setters
    public static void setOn(boolean value){
        on = value;
    }
}
