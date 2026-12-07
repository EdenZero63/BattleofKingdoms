import action.AttackAction;
import action.DefendAction;
import action.PassAction;
import action.SpecialAction;
import board.Battlefield;
import board.Position;
import character.Archer;
import character.Mage;
import character.Warrior;
import exception.AbilityUnavailableException;
import exception.GameException;
import exception.InvalidTargetException;
import game.Game;
import game.Player;

//spec 14: combat: ranges, damage, Shield/Defend reduction and elimination (Roles 2, 5)
public class CombatTest{

    public static void run(){
        Check.section("Combat");
        meleeRange();
        archerRange();
        damageReduction();
        elimination();
        rangeMatchesAttack();
    }

    //the range the ui shows (AttackAction.inRange) must match what an attack really allows, on every square
    private static void rangeMatchesAttack(){
        String[] types = {"Warrior", "Archer", "Mage"};
        for(int t = 0; t < types.length; t++){
            int mismatches = 0;
            int inRangeCount = 0;
            for(int row = 0; row < Battlefield.SIZE; row++){
                for(int col = 0; col < Battlefield.SIZE; col++){
                    Battlefield field = new Battlefield();
                    Player p1 = new Player("P1", 1);
                    Player p2 = new Player("P2", 2);
                    character.GameCharacter attacker = types[t].equals("Warrior") ? new Warrior("A", p1)
                        : types[t].equals("Archer") ? (character.GameCharacter) new Archer("A", p1) : new Mage("A", p1);
                    Check.place(field, attacker, 3, 3);
                    field.addObstacle(new Position(3, 5));      //blocks the row to the right after 1 square
                    Check.place(field, new Mage("Ally", p1), 1, 3); //blocks the column upward after 1 square
                    Position square = new Position(row, col);
                    if(!field.isFree(square)){
                        continue;
                    }
                    Warrior dummy = new Warrior("Dummy", p2);
                    Check.place(field, dummy, row, col);
                    Game game = Check.emptyGame(field, p1, p2);
                    boolean shown = AttackAction.inRange(field, attacker, square);
                    boolean allowed = Check.tryAction(game, attacker, new AttackAction(dummy)) == null;
                    if(shown != allowed){
                        mismatches++;
                        System.out.println("        mismatch at " + square + ": shown " + shown + ", allowed " + allowed);
                    }
                    if(shown){
                        inRangeCount++;
                    }
                }
            }
            int expected = types[t].equals("Archer") ? 8 : 4; //archer: up 1 (ally next), right 1 (rock next), down 3, left 3. melee: the 4 squares next to it
            Check.equal(types[t] + ": shown range matches real attacks on all 64 squares (mismatches)", 0, mismatches);
            Check.equal(types[t] + ": squares in range around rocks and allies", expected, inRangeCount);
        }
    }

    //warriors and mages hit only the 4 squares next to them, never allies
    private static void meleeRange(){
        Battlefield field = new Battlefield();
        Player p1 = new Player("P1", 1);
        Player p2 = new Player("P2", 2);
        Warrior w = new Warrior("Warrior", p1);
        Mage ally = new Mage("Ally", p1);
        Mage next = new Mage("Next", p2);
        Mage diagonal = new Mage("Diagonal", p2);
        Mage twoAway = new Mage("TwoAway", p2);
        Check.place(field, w, 3, 3);
        Check.place(field, ally, 2, 3);
        Check.place(field, next, 3, 4);
        Check.place(field, diagonal, 4, 4);
        Check.place(field, twoAway, 3, 1);
        Game game = Check.emptyGame(field, p1, p2);

        Check.isTrue("warrior hits the enemy next to it", Check.tryAction(game, w, new AttackAction(next)) == null);
        Check.equal("mage 60 hp - warrior 25 attack", 35, next.getHp());
        Check.threw("warrior can't hit diagonally", Check.tryAction(game, w, new AttackAction(diagonal)), InvalidTargetException.class);
        Check.threw("warrior can't hit 2 squares away", Check.tryAction(game, w, new AttackAction(twoAway)), InvalidTargetException.class);
        Check.threw("no friendly fire", Check.tryAction(game, w, new AttackAction(ally)), InvalidTargetException.class);
        Check.threw("can't attack yourself", Check.tryAction(game, w, new AttackAction(w)), InvalidTargetException.class);
        Check.isTrue("refused attacks did no damage", diagonal.getHp() == 60 && twoAway.getHp() == 60 && ally.getHp() == 60);
    }

    //archer: up to 3 in a straight clear line
    private static void archerRange(){
        Battlefield field = new Battlefield();
        Player p1 = new Player("P1", 1);
        Player p2 = new Player("P2", 2);
        Archer a = new Archer("Archer", p1);
        Warrior inRange = new Warrior("InRange", p2);
        Warrior tooFar = new Warrior("TooFar", p2);
        Warrior diagonal = new Warrior("Diagonal", p2);
        Warrior behindRock = new Warrior("BehindRock", p2);
        Warrior behindFriend = new Warrior("BehindFriend", p2);
        Mage shield = new Mage("InTheWay", p2);
        Check.place(field, a, 3, 3);
        Check.place(field, inRange, 3, 6);    //3 to the right
        Check.place(field, tooFar, 7, 3);     //4 down
        Check.place(field, diagonal, 4, 4);
        field.addObstacle(new Position(2, 3));
        Check.place(field, behindRock, 1, 3); //rock at (2,3) in between
        Check.place(field, shield, 3, 2);
        Check.place(field, behindFriend, 3, 1); //(3,2) has a character in between
        Game game = Check.emptyGame(field, p1, p2);

        Check.isTrue("archer hits at range 3 in a clear row", Check.tryAction(game, a, new AttackAction(inRange)) == null);
        Check.equal("warrior 100 hp - archer 20 attack", 80, inRange.getHp());
        Check.threw("archer can't hit 4 away", Check.tryAction(game, a, new AttackAction(tooFar)), InvalidTargetException.class);
        Check.threw("archer can't hit diagonally", Check.tryAction(game, a, new AttackAction(diagonal)), InvalidTargetException.class);
        Check.threw("an obstacle blocks the shot", Check.tryAction(game, a, new AttackAction(behindRock)), InvalidTargetException.class);
        Check.threw("a character blocks the shot", Check.tryAction(game, a, new AttackAction(behindFriend)), InvalidTargetException.class);
        Check.isTrue("archer can still hit the first character in the line", Check.tryAction(game, a, new AttackAction(shield)) == null);
    }

    //defend 25% off and shield 50% off, both rounded down (Design.md section 3: damage - damage * N / 100)
    private static void damageReduction(){
        Battlefield field = new Battlefield();
        Player p1 = new Player("P1", 1);
        Player p2 = new Player("P2", 2);
        Warrior w1 = new Warrior("Warrior1", p1);
        Mage m2 = new Mage("Mage2", p2);
        Warrior w2 = new Warrior("Warrior2", p2);
        Check.place(field, w1, 3, 3);
        Check.place(field, m2, 3, 4);
        Check.place(field, w2, 2, 3);
        Game game = Check.emptyGame(field, p1, p2);

        //player 1 passes, player 2's mage defends
        Check.tryAction(game, w1, new PassAction());
        game.endTurn();
        Check.isTrue("mage defends", Check.tryAction(game, m2, new DefendAction()) == null && m2.isDefending());
        Check.threw("can't defend twice", Check.tryAction(game, m2, new DefendAction()), AbilityUnavailableException.class);
        game.endTurn();
        Check.isTrue("defend lasts through the other player's turn", m2.isDefending());

        //25 - 25*25/100 = 25 - 6 = 19
        Check.tryAction(game, w1, new AttackAction(m2));
        Check.equal("defend: a 25 hit does 19", 60 - 19, m2.getHp());
        Check.isTrue("defend ends after the hit", !m2.isDefending());
        Check.tryAction(game, w1, new AttackAction(m2));
        Check.equal("next hit is full damage again", 60 - 19 - 25, m2.getHp());

        //shield: 25 - 25*50/100 = 25 - 12 = 13
        game.endTurn();
        Check.isTrue("warrior raises shield", Check.tryAction(game, w2, new SpecialAction(null)) == null && w2.isShielded());
        game.endTurn();
        Check.tryAction(game, w1, new AttackAction(w2));
        Check.equal("shield: a 25 hit does 13", 100 - 13, w2.getHp());
        Check.isTrue("shield ends after the hit", !w2.isShielded());

        //hp never goes below 0
        Mage fragile = new Mage("Fragile", p2);
        fragile.takeDamage(1000);
        Check.equal("hp stops at 0", 0, fragile.getHp());
        Check.isTrue("0 hp is eliminated", fragile.isEliminated());
        fragile.takeDamage(-50);
        Check.equal("negative damage doesn't heal", 0, fragile.getHp());
    }

    //0 hp: off the board, announced, can't act or be targeted
    private static void elimination(){
        Battlefield field = new Battlefield();
        Player p1 = new Player("P1", 1);
        Player p2 = new Player("P2", 2);
        Mage m1 = new Mage("Mage1", p1);
        Mage m2 = new Mage("Mage2", p2);
        Warrior w2 = new Warrior("Warrior2", p2);
        p1.addCharacter(m1);
        p2.addCharacter(m2);
        p2.addCharacter(w2);
        Check.place(field, m1, 3, 3);
        Check.place(field, m2, 3, 4);
        Check.place(field, w2, 6, 6);
        Game game = Check.emptyGame(field, p1, p2);

        m2.takeDamage(30); //30 hp left, one mage hit kills it
        String result = null;
        try{
            result = game.performAction(m1, new AttackAction(m2));
        }catch(GameException e){
            result = null;
        }
        Check.isTrue("the attack result announces the elimination", result != null && result.contains("eliminated"));
        Check.isTrue("eliminated mage is off the board", field.getCharacterAt(new Position(3, 4)) == null && m2.getPosition() == null);
        Check.equal("player 2 has 1 character left", 1, p2.getAliveCharacters().size());
        Check.threw("can't attack an eliminated character", Check.tryAction(game, m1, new AttackAction(m2)), InvalidTargetException.class);

        game.endTurn();
        Check.threw("an eliminated character can't act", Check.tryAction(game, m2, new DefendAction()), GameException.class);
        Check.threw("an eliminated character can't move", Check.tryMove(game, m2, new Position(5, 5)), GameException.class);
    }
}
