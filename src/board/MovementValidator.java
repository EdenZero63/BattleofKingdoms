package board;

import exception.InvalidMoveException;
import java.util.HashMap;
import java.util.LinkedList;

//owner: Role 1 (map and movement)
//checks a move with BFS: a real path around obstacles and characters, within the move range
public class MovementValidator{

    //up, down, left, right (no diagonals)
    private static final int[] ROW_STEPS = {-1, 1, 0, 0};
    private static final int[] COL_STEPS = {0, 0, -1, 1};

    //true when 'to' can be reached from 'from' in maxSteps steps or less
    public boolean canReach(Battlefield field, Position from, Position to, int maxSteps){
        if(from == null || !field.isFree(to)){
            return false;
        }
        //steps needed to get to each square found so far, also stops us visiting a square twice
        HashMap<Position, Integer> steps = new HashMap<Position, Integer>();
        LinkedList<Position> queue = new LinkedList<Position>();
        steps.put(from, 0);
        queue.add(from);

        while(!queue.isEmpty()){
            Position current = queue.removeFirst();
            int used = steps.get(current);
            if(current.equals(to)){
                return true;
            }
            //out of steps, don't look further from here
            if(used == maxSteps){
                continue;
            }
            for(int i = 0; i < ROW_STEPS.length; i++){
                Position next = new Position(current.getRow() + ROW_STEPS[i], current.getCol() + COL_STEPS[i]);
                //can't walk through obstacles or other characters
                if(field.isFree(next) && !steps.containsKey(next)){
                    steps.put(next, used + 1);
                    queue.add(next);
                }
            }
        }
        return false;
    }

    //throws with a message that says why the move is not allowed
    public void checkMove(Battlefield field, Position from, Position to, int maxSteps) throws InvalidMoveException{
        if(!field.isInside(to)){
            throw new InvalidMoveException("That square is off the map.");
        }
        if(to.equals(from)){
            throw new InvalidMoveException("It's already on that square. Press Enter to stay.");
        }
        if(field.isObstacle(to)){
            throw new InvalidMoveException("There's an obstacle on that square.");
        }
        if(field.getCharacterAt(to) != null){
            throw new InvalidMoveException("Someone is already standing there.");
        }
        if(!canReach(field, from, to, maxSteps)){
            throw new InvalidMoveException("Too far: there's no path there in " + maxSteps + " steps or less.");
        }
    }
}
