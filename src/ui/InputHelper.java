package ui;

import board.Battlefield;
import board.Position;
import game.Player;
import java.util.Scanner;

//owner: Role 8 (console ui)
//reads what the players type so bad input never crashes us
//if the input runs out (ctrl+z / ctrl+d) nextLine throws NoSuchElementException, ConsoleUI.run catches that
public class InputHelper{

    //fields
    private Scanner scanner;

    //constructors, the second one lets tests feed in fake typing
    public InputHelper(){
        this.scanner = new Scanner(System.in);
    }

    public InputHelper(Scanner scanner){
        this.scanner = scanner;
    }

    //keeps asking until we get a whole number between min and max
    public int readInt(String prompt, int min, int max){
        while(true){
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try{
                int n = Integer.parseInt(line);
                if(n >= min && n <= max){
                    return n;
                }
                System.out.println("Pick a number from " + min + " to " + max + ".");
            }catch(NumberFormatException e){
                System.out.println("That's not a number. Pick a number from " + min + " to " + max + ".");
            }
        }
    }

    //asks for a square like B3 (see parsePosition), numbered from the viewer's side
    public Position readPosition(String prompt, Player viewer){
        while(true){
            System.out.print(prompt);
            Position pos = parsePosition(scanner.nextLine(), viewer);
            if(pos != null){
                return pos;
            }
        }
    }

    //same as readPosition, but pressing enter on an empty line gives back null (used for "stay put")
    public Position readPositionOrSkip(String prompt, Player viewer){
        while(true){
            System.out.print(prompt);
            String line = scanner.nextLine();
            if(line.trim().length() == 0){
                return null;
            }
            Position pos = parsePosition(line, viewer);
            if(pos != null){
                return pos;
            }
        }
    }

    //turns a chess style square like "B3" into a Position (col B = 1, the row depends on who's typing, see BoardRenderer.rowIndex)
    //b3, B 3 and 3B all work too. prints what's wrong and returns null if it can't
    private Position parsePosition(String line, Player viewer){
        char lastLetter = (char) ('A' + Battlefield.SIZE - 1);
        String s = line.trim().toUpperCase().replace(" ", "").replace(",", "");
        if(s.length() != 2){
            System.out.println("Type a square as a letter and a number, like B3.");
            return null;
        }
        char letter;
        char digit;
        if(Character.isLetter(s.charAt(0)) && Character.isDigit(s.charAt(1))){
            letter = s.charAt(0);
            digit = s.charAt(1);
        }else if(Character.isDigit(s.charAt(0)) && Character.isLetter(s.charAt(1))){
            letter = s.charAt(1);
            digit = s.charAt(0);
        }else{
            System.out.println("Type a square as a letter and a number, like B3.");
            return null;
        }
        int col = letter - 'A';
        int number = digit - '0';
        if(col < 0 || col >= Battlefield.SIZE || number < 1 || number > Battlefield.SIZE){
            System.out.println("That square isn't on the board. Columns are A-" + lastLetter
                + ", rows are 1-" + Battlefield.SIZE + ".");
            return null;
        }
        return new Position(BoardRenderer.rowIndex(number, viewer), col);
    }

    //y/n question
    public boolean readYesNo(String prompt){
        while(true){
            System.out.print(prompt);
            String line = scanner.nextLine().trim().toLowerCase();
            if(line.equals("y") || line.equals("yes")){
                return true;
            }
            if(line.equals("n") || line.equals("no")){
                return false;
            }
            System.out.println("Type y or n.");
        }
    }

    //closes the scanner when the game exits
    public void close(){
        scanner.close();
    }
}
