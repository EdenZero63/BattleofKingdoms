package game;

import action.Action;
import board.Battlefield;
import board.MovementValidator;
import board.Position;
import character.GameCharacter;
import exception.GameException;
import exception.InvalidMoveException;

//owner: Role 7 (game flow)
//the whole game state: battlefield, both players, whose turn it is
//ui calls these methods, it never changes the state itself
public class Game{

    //fields
    private Battlefield battlefield;
    private MovementValidator validator;
    private Player player1;
    private Player player2;
    private Player currentPlayer;
    private int turnNumber;
    private Player winner; //null until someone wins

    //constructor
    public Game(Battlefield battlefield, Player player1, Player player2){
        this.battlefield = battlefield;
        this.validator = new MovementValidator();
        this.player1 = player1;
        this.player2 = player2;
        this.currentPlayer = player1;
        this.turnNumber = 1;
    }

    public Player getOpponent(Player p){
        return (p == player1) ? player2 : player1;
    }

    //checks the path then moves, nothing changes if the move is not allowed
    public void moveCharacter(GameCharacter c, Position to) throws InvalidMoveException{
        if(c == null){
            throw new InvalidMoveException("No character selected.");
        }
        if(c.isEliminated()){
            throw new InvalidMoveException(c.getName() + " is eliminated and cannot move.");
        }
        if(c.getOwner() != currentPlayer){
            throw new InvalidMoveException("Only " + currentPlayer.getName() + " can move " + c.getName() + ".");
        }
        validator.checkMove(battlefield, c.getPosition(), to, c.getMoveRange());
        battlefield.moveCharacter(c, to);
    }

    //runs one action for the selected character and returns what happened for the ui
    //if it throws, the turn is not used up and the player picks again
    public String performAction(GameCharacter actor, Action action) throws GameException{
        if(actor == null){
            throw new GameException("No character selected.");
        }
        if(actor.isEliminated()){
            throw new GameException(actor.getName() + " is eliminated and cannot act.");
        }
        if(actor.getOwner() != currentPlayer){
            throw new GameException("Only " + currentPlayer.getName() + " can command " + actor.getName() + ".");
        }
        String result = action.execute(this, actor);
        String eliminatedMsg = removeEliminated();
        if(!eliminatedMsg.isEmpty()){
            result = result + "\n" + eliminatedMsg;
        }
        return result;
    }

    //takes eliminated characters off the map, returns one message per elimination ("" if none)
    public String removeEliminated(){
        StringBuilder sb = new StringBuilder();
        Player[] players = {player1, player2};
        for(Player p : players){
            for(GameCharacter c : p.getCharacters()){
                if(c.isEliminated() && c.getPosition() != null && battlefield.getCharacterAt(c.getPosition()) == c){
                    battlefield.removeCharacter(c);
                    if(sb.length() > 0){
                        sb.append("\n");
                    }
                    sb.append(p.getName()).append("'s ").append(c.getName()).append(" has been eliminated!");
                }
            }
        }
        return sb.toString();
    }

    //end of turn: endTurn() on the current player's characters, check victory,
    //then switch players, turnNumber++, and startTurn() on the new player's characters
    public void endTurn(){
        //1. update cooldowns on current player's surviving characters
        for(GameCharacter c : currentPlayer.getAliveCharacters()){
            c.endTurn();
        }

        //2. check if opponent has no survivors left
        Player opponent = getOpponent(currentPlayer);
        if(!opponent.hasSurvivors()){
            winner = currentPlayer;
            return;
        }

        //3. switch active player and advance turn counter
        currentPlayer = opponent;
        turnNumber++;

        //4. start new player's turn (expires Shield/Defend)
        for(GameCharacter c : currentPlayer.getAliveCharacters()){
            c.startTurn();
        }
    }

    public boolean isGameOver(){
        return winner != null;
    }

    //getters
    public Battlefield getBattlefield(){
        return battlefield;
    }

    public Player getPlayer1(){
        return player1;
    }

    public Player getPlayer2(){
        return player2;
    }

    public Player getCurrentPlayer(){
        return currentPlayer;
    }

    public int getTurnNumber(){
        return turnNumber;
    }

    public Player getWinner(){
        return winner;
    }
}