import board.Battlefield;
import board.Position;
import character.Archer;
import character.GameCharacter;
import character.Mage;
import character.Warrior;
import game.Game;
import game.Player;
import game.Setup;
import item.HealthPotion;
import item.Inventory;

//spec 14: initialization: dimensions, positions, character attributes and starting inventories (Roles 1, 2, 7)
public class InitializationTest{

    public static void run(){
        Check.section("Initialization");
        Game game = Setup.createDefault();
        Battlefield field = game.getBattlefield();

        //board size
        Check.equal("board is 8 wide", 8, Battlefield.SIZE);
        Check.isTrue("(7,7) is inside, (8,0) and (0,8) are not",
            field.isInside(new Position(7, 7)) && !field.isInside(new Position(8, 0)) && !field.isInside(new Position(0, 8)));

        //obstacles, spec 3.2
        Check.isTrue("obstacles at (2,3) and (4,4)", field.isObstacle(new Position(2, 3)) && field.isObstacle(new Position(4, 4)));
        int obstacles = 0;
        for(int row = 0; row < Battlefield.SIZE; row++){
            for(int col = 0; col < Battlefield.SIZE; col++){
                if(field.isObstacle(new Position(row, col))){
                    obstacles++;
                }
            }
        }
        Check.equal("exactly 2 obstacles", 2, obstacles);

        //starting squares, spec 3.2
        Player p1 = game.getPlayer1();
        Player p2 = game.getPlayer2();
        checkStart(field, 0, 0, "Warrior", p1);
        checkStart(field, 0, 1, "Archer", p1);
        checkStart(field, 0, 2, "Mage", p1);
        checkStart(field, 7, 5, "Warrior", p2);
        checkStart(field, 7, 6, "Archer", p2);
        checkStart(field, 7, 7, "Mage", p2);
        Check.equal("player 1 has 3 characters", 3, p1.getCharacters().size());
        Check.equal("player 2 has 3 characters", 3, p2.getCharacters().size());

        //stats, spec 4
        checkStats(new Warrior("W", p1), 100, 25, 2, 1);
        checkStats(new Archer("A", p1), 70, 20, 3, 3);
        checkStats(new Mage("M", p1), 60, 30, 2, 1);

        //potions, spec 8: warrior and archer carry one, mage none, capacity 3
        for(GameCharacter c : p1.getCharacters()){
            checkPotions(c);
        }
        for(GameCharacter c : p2.getCharacters()){
            checkPotions(c);
        }
        Check.equal("inventory capacity", 3, Inventory.CAPACITY);

        //turn order, spec 3.1
        Check.isTrue("player 1 goes first", game.getCurrentPlayer() == p1);
        Check.equal("turn number starts at 1", 1, game.getTurnNumber());
        Check.isTrue("nobody has won yet", !game.isGameOver() && game.getWinner() == null);
    }

    private static void checkStart(Battlefield field, int row, int col, String type, Player owner){
        GameCharacter c = field.getCharacterAt(new Position(row, col));
        boolean ok = c != null && c.getType().equals(type) && c.getOwner() == owner
            && c.getPosition().equals(new Position(row, col));
        Check.isTrue(owner.getName() + " " + type + " starts at (" + row + "," + col + ")", ok);
    }

    private static void checkStats(GameCharacter c, int hp, int attack, int move, int range){
        boolean ok = c.getMaxHp() == hp && c.getHp() == hp && c.getAttack() == attack
            && c.getMoveRange() == move && c.getAttackRange() == range;
        Check.isTrue(c.getType() + " stats: hp " + hp + ", attack " + attack + ", move " + move + ", range " + range, ok);
    }

    private static void checkPotions(GameCharacter c){
        int expected = c.getType().equals("Mage") ? 0 : 1;
        int potions = 0;
        for(int i = 0; i < c.getInventory().getItems().size(); i++){
            if(c.getInventory().getItems().get(i) instanceof HealthPotion){
                potions++;
            }
        }
        Check.equal(c.getOwner().getName() + " " + c.getType() + " starts with " + expected + " potion(s)", expected, potions);
    }
}
