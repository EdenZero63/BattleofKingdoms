package item;

import exception.InventoryException;
import java.util.ArrayList;

//owner: Role 6 (trading and inventory)
//each character's own bag, holds at most 3 items
public class Inventory{

    //fields
    public static final int CAPACITY = 3;
    private ArrayList<Item> items;

    //constructor
    public Inventory(){
        this.items = new ArrayList<Item>();
    }

    //throws when the bag is full
    public void add(Item item) throws InventoryException{
        if (isFull()){
            throw new InventoryException("Inventory is full");
        }

        items.add(item);
    }

    //throws when the item isn't in here
    public void remove(Item item) throws InventoryException{
       if (!items.remove(item)){
        throw new InventoryException("Item not found in inventory");
       }
    }

    public boolean isFull(){
        return items.size() >= CAPACITY;
    }

    public boolean isEmpty(){
        return items.size() == 0;
    }

    //first item with this name, null if there isn't one
    public Item findByName(String name){
        for (int i = 0; i < items.size(); i++){
            Item item = items.get(i);

            if (item.getName().equals(name)){
                return item;
            }
        }
        
        return null;
    }

    //getters
    //a copy, so nobody can add items without the capacity check
    public ArrayList<Item> getItems(){
        return new ArrayList<Item>(items);
    }
}
