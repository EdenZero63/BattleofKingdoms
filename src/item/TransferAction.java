package item;

import action.Action;
import character.GameCharacter;
import exception.GameException;
import exception.InventoryException;
import game.Game;

//owner: Role 6 (trading and inventory)
//gives one item to a friendly character standing right next to the actor
public class TransferAction implements Action{

    //fields
    private GameCharacter receiver;
    private Item item;

    //constructor
    public TransferAction(GameCharacter receiver, Item item){
        this.receiver = receiver;
        this.item = item;
    }

    @Override
    public String execute(Game game, GameCharacter actor) throws GameException{
        if (actor.getOwner() != receiver.getOwner()){ 
            throw new InventoryException("Must be on your team");
        }

        if (actor.isEliminated() || receiver.isEliminated()){
            throw new InventoryException("Character must be alive");
        }

        if (actor.getPosition().distanceTo(receiver.getPosition()) != 1){
            throw new InventoryException("Teammate must be next to you");
        } 

        Inventory actorInventory = actor.getInventory();
        Inventory receiverInventory = receiver.getInventory();

        if (receiverInventory.isFull()){
            throw new InventoryException("Teammate's inventory is full");
        }

        actorInventory.remove(item);
        receiverInventory.add(item);

        return actor.getName() + " gave " + item.getName() + " to " + receiver.getName() + "!";
    }

    @Override
    public String getName(){
        return "Transfer Item";
    }
}
