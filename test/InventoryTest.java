import action.PassAction;
import board.Battlefield;
import character.Archer;
import character.Mage;
import character.Warrior;
import exception.GameException;
import exception.InventoryException;
import game.Game;
import game.Player;
import item.HealthPotion;
import item.Inventory;
import item.Item;
import item.TransferAction;
import item.UsePotionAction;

//spec 14: inventory: potion use, capacity, transfers and invalid operations (Role 6)
public class InventoryTest{

    public static void run(){
        Check.section("Inventory");
        potions();
        capacity();
        transfers();
    }

    //spec 8.1: +30, never over max, used up, not at full hp
    private static void potions(){
        Battlefield field = new Battlefield();
        Player p1 = new Player("P1", 1);
        Player p2 = new Player("P2", 2);
        Warrior w = new Warrior("Warrior", p1);
        Archer a = new Archer("Archer", p1);
        Check.place(field, w, 0, 0);
        Check.place(field, a, 0, 1);
        Game game = Check.emptyGame(field, p1, p2);
        Item wPotion = give(w);
        Item aPotion = give(a);

        Check.threw("can't drink a potion at full health", Check.tryAction(game, w, new UsePotionAction(wPotion)), InventoryException.class);
        Check.equal("and the potion is kept", 1, w.getInventory().getItems().size());

        w.takeDamage(50);
        Check.isTrue("drinks a potion when hurt", Check.tryAction(game, w, new UsePotionAction(wPotion)) == null);
        Check.equal("potion heals 30 (100 - 50 + 30)", 80, w.getHp());
        Check.isTrue("the potion is gone after use", w.getInventory().isEmpty());
        Check.threw("can't drink the same potion twice", Check.tryAction(game, w, new UsePotionAction(wPotion)), InventoryException.class);

        a.takeDamage(10);
        Check.tryAction(game, a, new UsePotionAction(aPotion));
        Check.equal("potion stops at max hp (60 + 30 -> 70)", 70, a.getHp());
    }

    //spec 8: 3 items per character
    private static void capacity(){
        Inventory bag = new Inventory();
        InventoryException fourth = null;
        try{
            bag.add(new HealthPotion());
            bag.add(new HealthPotion());
            bag.add(new HealthPotion());
            bag.add(new HealthPotion());
        }catch(InventoryException e){
            fourth = e;
        }
        Check.threw("a 4th item is refused", fourth, InventoryException.class);
        Check.equal("the bag still holds 3", 3, bag.getItems().size());

        //getItems gives a copy, so it can't be used to skip the capacity check
        bag.getItems().add(new HealthPotion());
        Check.equal("adding to the returned list doesn't change the bag", 3, bag.getItems().size());

        InventoryException missing = null;
        try{
            bag.remove(new HealthPotion());
        }catch(InventoryException e){
            missing = e;
        }
        Check.threw("removing an item that isn't there is refused", missing, InventoryException.class);
    }

    //spec 8.2: one item to a friendly character next to you, receiver needs room, nobody eliminated
    private static void transfers(){
        Battlefield field = new Battlefield();
        Player p1 = new Player("P1", 1);
        Player p2 = new Player("P2", 2);
        Warrior giver = new Warrior("Giver", p1);
        Mage next = new Mage("Next", p1);
        Archer diagonal = new Archer("Diagonal", p1);
        Archer full = new Archer("Full", p1);
        Mage dead = new Mage("Dead", p1);
        Warrior enemy = new Warrior("Enemy", p2);
        Check.place(field, giver, 3, 3);
        Check.place(field, next, 3, 4);
        Check.place(field, diagonal, 4, 4);
        Check.place(field, full, 2, 3);
        Check.place(field, enemy, 4, 3);
        Game game = Check.emptyGame(field, p1, p2);
        Item potion = give(giver);
        give(full);
        give(full);
        give(full);

        Check.threw("can't give to an enemy", Check.tryAction(game, giver, new TransferAction(enemy, potion)), InventoryException.class);
        Check.threw("can't give diagonally", Check.tryAction(game, giver, new TransferAction(diagonal, potion)), InventoryException.class);
        Check.threw("can't give to a full bag", Check.tryAction(game, giver, new TransferAction(full, potion)), InventoryException.class);
        Check.equal("the full bag still has 3", 3, full.getInventory().getItems().size());
        dead.takeDamage(1000);
        Check.threw("can't give to an eliminated character", Check.tryAction(game, giver, new TransferAction(dead, potion)), InventoryException.class);
        Check.equal("refused transfers kept the potion", 1, giver.getInventory().getItems().size());

        Check.isTrue("gives the potion to the teammate next to it", Check.tryAction(game, giver, new TransferAction(next, potion)) == null);
        Check.isTrue("the potion moved bags", giver.getInventory().isEmpty() && next.getInventory().getItems().contains(potion));
        Check.threw("can't give an item you don't have", Check.tryAction(game, giver, new TransferAction(next, potion)), InventoryException.class);

        //an eliminated character can't use items (Game refuses before the item runs)
        Mage holder = new Mage("Holder", p1);
        Check.place(field, holder, 7, 7);
        Item p = give(holder);
        holder.takeDamage(1000);
        GameException e = Check.tryAction(game, holder, new UsePotionAction(p));
        Check.threw("an eliminated character can't use a potion", e, GameException.class);
        Check.isTrue("p1 can still pass", Check.tryAction(game, giver, new PassAction()) == null);
    }

    //adds a potion for the test and returns it
    private static Item give(character.GameCharacter c){
        Item potion = new HealthPotion();
        try{
            c.getInventory().add(potion);
        }catch(InventoryException e){
            throw new IllegalStateException("test setup is wrong: " + e.getMessage());
        }
        return potion;
    }
}
