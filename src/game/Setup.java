package game;

import board.Battlefield;
import board.Position;
import character.Archer;
import character.Mage;
import character.Warrior;
import exception.InvalidMoveException;
import exception.InventoryException;
import item.HealthPotion;

//owner: Role 7 (game flow)
//builds the starting game from spec 3.2, so there's no manual setup
public class Setup{

    //player 1: W (0,0)  A (0,1)  M (0,2)
    //player 2: w (7,5)  a (7,6)  m (7,7)
    //obstacles: (2,3) and (4,4)
    //potions: one for each warrior and archer, mage starts with none
    public static Game createDefault(){
        Battlefield board = new Battlefield();
        Player p1 = new Player("Player 1", 1);
        Player p2 = new Player("Player 2", 2);

        //place obstacles
        board.addObstacle(new Position(2, 3));
        board.addObstacle(new Position(4, 4));

        //create player 1 characters
        Warrior w1 = new Warrior("Warrior", p1);
        Archer a1 = new Archer("Archer", p1);
        Mage m1 = new Mage("Mage", p1);

        p1.addCharacter(w1);
        p1.addCharacter(a1);
        p1.addCharacter(m1);

        //create player 2 characters
        Warrior w2 = new Warrior("Warrior", p2);
        Archer a2 = new Archer("Archer", p2);
        Mage m2 = new Mage("Mage", p2);

        p2.addCharacter(w2);
        p2.addCharacter(a2);
        p2.addCharacter(m2);

        //give potions and place all 6 characters on the board
        try{
            w1.getInventory().add(new HealthPotion());
            a1.getInventory().add(new HealthPotion());
            w2.getInventory().add(new HealthPotion());
            a2.getInventory().add(new HealthPotion());

            board.placeCharacter(w1, new Position(0, 0));
            board.placeCharacter(a1, new Position(0, 1));
            board.placeCharacter(m1, new Position(0, 2));

            board.placeCharacter(w2, new Position(7, 5));
            board.placeCharacter(a2, new Position(7, 6));
            board.placeCharacter(m2, new Position(7, 7));
        }catch(InvalidMoveException | InventoryException e){
            throw new IllegalStateException(e.getMessage());
        }

        return new Game(board, p1, p2);
    }
}