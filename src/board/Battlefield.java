package board;

import character.GameCharacter;
import exception.InvalidMoveException;

//owner: Role 1 (map and movement)
//the 8x8 grid: where the obstacles are and who stands on each square
public class Battlefield{

    //fields
    public static final int SIZE = 8;
    private GameCharacter[][] squares; //null when empty
    private boolean[][] obstacles;

    //constructor
    public Battlefield(){
        squares = new GameCharacter[SIZE][SIZE];
        obstacles = new boolean[SIZE][SIZE];
    }

    //false for anything off the map
    public boolean isInside(Position pos){
        if(pos == null){
            return false;
        }
        return pos.getRow() >= 0 && pos.getRow() < SIZE && pos.getCol() >= 0 && pos.getCol() < SIZE;
    }

    //off the map counts as no obstacle, isInside catches that
    public boolean isObstacle(Position pos){
        if(!isInside(pos)){
            return false;
        }
        return obstacles[pos.getRow()][pos.getCol()];
    }

    //inside the map, no obstacle, nobody standing there
    public boolean isFree(Position pos){
        return isInside(pos) && !isObstacle(pos) && getCharacterAt(pos) == null;
    }

    //null when the square is empty or off the map
    public GameCharacter getCharacterAt(Position pos){
        if(!isInside(pos)){
            return null;
        }
        return squares[pos.getRow()][pos.getCol()];
    }

    //used by Setup at the start
    public void addObstacle(Position pos){
        if(!isInside(pos)){
            throw new IllegalArgumentException("Obstacle " + pos + " is off the map.");
        }
        obstacles[pos.getRow()][pos.getCol()] = true;
    }

    //puts a character on an empty square and sets its position
    public void placeCharacter(GameCharacter c, Position pos) throws InvalidMoveException{
        if(!isFree(pos)){
            throw new InvalidMoveException("Can't place " + c.getName() + " on " + pos + ", the square isn't free.");
        }
        squares[pos.getRow()][pos.getCol()] = c;
        c.setPosition(pos);
    }

    //moves a character, the path was already checked by MovementValidator
    //still checks the square so the board can never end up with two characters on one square
    public void moveCharacter(GameCharacter c, Position to) throws InvalidMoveException{
        if(!isFree(to)){
            throw new InvalidMoveException("That square isn't free.");
        }
        Position from = c.getPosition();
        if(from != null){
            squares[from.getRow()][from.getCol()] = null;
        }
        squares[to.getRow()][to.getCol()] = c;
        c.setPosition(to);
    }

    //takes an eliminated character off the map
    public void removeCharacter(GameCharacter c){
        Position pos = c.getPosition();
        if(pos != null && getCharacterAt(pos) == c){
            squares[pos.getRow()][pos.getCol()] = null;
        }
        c.setPosition(null);
    }

    //true when nothing stands between from and to (same row or col only)
    //used by archer attacks and power shot
    public boolean isLineClear(Position from, Position to){
        //not in a straight line means there's no line to be clear
        if(!from.isInLineWith(to)){
            return false;
        }
        //one step at a time toward 'to': -1, 0 or +1 on each axis
        int rowStep = Integer.signum(to.getRow() - from.getRow());
        int colStep = Integer.signum(to.getCol() - from.getCol());
        int row = from.getRow() + rowStep;
        int col = from.getCol() + colStep;
        //only the squares in between, from and to themselves don't block
        while(row != to.getRow() || col != to.getCol()){
            Position between = new Position(row, col);
            if(isObstacle(between) || getCharacterAt(between) != null){
                return false;
            }
            row += rowStep;
            col += colStep;
        }
        return true;
    }
}
