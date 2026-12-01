package item;

import action.Action;
import character.GameCharacter;
import exception.GameException;
import exception.InventoryException;
import game.Game;

//owner: Role 6 (trading and inventory)
//uses an item from the actor's own inventory, then it's gone
public class UsePotionAction implements Action{

    //fields
    private Item item;

    //constructor
    public UsePotionAction(Item item){
        this.item = item;
    }

    @Override
    public String execute(Game game, GameCharacter actor) throws GameException{
        Inventory inventory = actor.getInventory();

        if (!inventory.getItems().contains(item)){
            throw new InventoryException("Item not found in Inventory"); 
        }

        item.use(actor);
        inventory.remove(item);

        return actor.getName() + " used " + item.getName() + "!"; 
    }

    @Override
    public String getName(){
        return "Use Potion";
    }
}
