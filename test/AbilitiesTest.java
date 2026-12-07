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

//spec 14: special abilities: Shield duration, Power Shot cooldown and Heal limits (Roles 2, 3, 4)
public class AbilitiesTest{

    public static void run(){
        Check.section("Abilities");
        shield();
        powerShot();
        heal();
    }

    //spec 4.1: 50% off the next hit, ends on that hit or at the warrior's next turn, can't stack
    private static void shield(){
        Battlefield field = new Battlefield();
        Player p1 = new Player("P1", 1);
        Player p2 = new Player("P2", 2);
        Warrior w = new Warrior("Warrior", p1);
        Warrior enemy = new Warrior("Enemy", p2);
        Check.place(field, w, 3, 3);
        Check.place(field, enemy, 5, 5);
        Game game = Check.emptyGame(field, p1, p2);

        Check.isTrue("shield is ready at the start", w.canUseSpecial());
        Check.isTrue("shield goes up", Check.tryAction(game, w, new SpecialAction(null)) == null && w.isShielded());
        Check.threw("can't raise shield while it's up", Check.tryAction(game, w, new SpecialAction(null)), AbilityUnavailableException.class);
        Check.threw("can't defend while shielded", Check.tryAction(game, w, new DefendAction()), AbilityUnavailableException.class);

        game.endTurn();
        Check.isTrue("shield lasts through the other player's turn", w.isShielded());
        game.endTurn();
        Check.isTrue("shield ends at the start of the warrior's next turn", !w.isShielded());
        Check.isTrue("shield can be used again later", Check.tryAction(game, w, new SpecialAction(null)) == null && w.isShielded());

        //shield and defend can't be combined the other way round either
        game.endTurn();
        game.endTurn();
        Check.isTrue("warrior defends", Check.tryAction(game, w, new DefendAction()) == null);
        Check.threw("can't raise shield while defending", Check.tryAction(game, w, new SpecialAction(null)), AbilityUnavailableException.class);
    }

    //spec 4.2: 35 damage, range 3, blocked like other shots, not on the archer's next 2 turns
    private static void powerShot(){
        Battlefield field = new Battlefield();
        Player p1 = new Player("P1", 1);
        Player p2 = new Player("P2", 2);
        Archer a = new Archer("Archer", p1);
        Mage ally = new Mage("Ally", p1);
        Warrior target = new Warrior("Target", p2);
        Warrior far = new Warrior("Far", p2);
        Check.place(field, a, 0, 0);
        Check.place(field, ally, 1, 0);
        Check.place(field, target, 0, 3);
        Check.place(field, far, 0, 5);
        Game game = Check.emptyGame(field, p1, p2);

        Check.threw("power shot can't target an ally", Check.tryAction(game, a, new SpecialAction(ally)), InvalidTargetException.class);
        Check.threw("power shot can't reach 5 away", Check.tryAction(game, a, new SpecialAction(far)), InvalidTargetException.class);
        Check.isTrue("refused shots don't start the cooldown", a.canUseSpecial());

        Check.isTrue("power shot hits at range 3", Check.tryAction(game, a, new SpecialAction(target)) == null);
        Check.equal("power shot does 35", 100 - 35, target.getHp());

        //count the archer's own turns: fired on turn 1
        game.endTurn(); //end of p1 turn 1
        game.endTurn(); //end of p2 turn 2
        Check.threw("archer's next turn: still on cooldown", Check.tryAction(game, a, new SpecialAction(target)), AbilityUnavailableException.class);
        game.endTurn();
        game.endTurn();
        Check.threw("archer's 2nd turn after: still on cooldown", Check.tryAction(game, a, new SpecialAction(target)), AbilityUnavailableException.class);
        Check.isTrue("normal attack still works during the cooldown", Check.tryAction(game, a, new AttackAction(target)) == null);
        game.endTurn();
        game.endTurn();
        Check.isTrue("archer's 3rd turn after: power shot is back", a.canUseSpecial());
        Check.isTrue("and it fires", Check.tryAction(game, a, new SpecialAction(target)) == null);

        //blocked by a character in the line
        Battlefield f2 = new Battlefield();
        Archer a2 = new Archer("Archer", p1);
        Mage inTheWay = new Mage("InTheWay", p1);
        Warrior behind = new Warrior("Behind", p2);
        Check.place(f2, a2, 4, 0);
        Check.place(f2, inTheWay, 4, 1);
        Check.place(f2, behind, 4, 2);
        Game g2 = Check.emptyGame(f2, p1, p2);
        Check.threw("power shot is blocked by a character", Check.tryAction(g2, a2, new SpecialAction(behind)), InvalidTargetException.class);
    }

    //spec 4.3: +20 to a friend within 2 squares (or itself), not over max, not the dead, twice per game
    private static void heal(){
        Battlefield field = new Battlefield();
        Player p1 = new Player("P1", 1);
        Player p2 = new Player("P2", 2);
        Mage m = new Mage("Mage", p1);
        Warrior friend = new Warrior("Friend", p1);
        Archer farFriend = new Archer("FarFriend", p1);
        Mage dead = new Mage("Dead", p1);
        Warrior enemy = new Warrior("Enemy", p2);
        Check.place(field, m, 3, 3);
        Check.place(field, friend, 4, 4);    //2 steps away (diagonal = 1 down + 1 right)
        Check.place(field, farFriend, 3, 6); //3 away
        Check.place(field, enemy, 3, 4);
        Game game = Check.emptyGame(field, p1, p2);

        Check.threw("can't heal at full health", Check.tryAction(game, m, new SpecialAction(friend)), InvalidTargetException.class);
        friend.takeDamage(30);
        farFriend.takeDamage(30);
        enemy.takeDamage(30);
        Check.threw("can't heal an enemy", Check.tryAction(game, m, new SpecialAction(enemy)), InvalidTargetException.class);
        Check.threw("can't heal 3 squares away", Check.tryAction(game, m, new SpecialAction(farFriend)), InvalidTargetException.class);
        dead.takeDamage(1000);
        Check.threw("can't revive an eliminated character", Check.tryAction(game, m, new SpecialAction(dead)), InvalidTargetException.class);
        Check.equal("refused heals don't use up a heal", 2, m.getHealsLeft());

        Check.isTrue("heals a friend 2 squares away", Check.tryAction(game, m, new SpecialAction(friend)) == null);
        Check.equal("+20 hp", 100 - 30 + 20, friend.getHp());
        Check.equal("1 heal left", 1, m.getHealsLeft());

        friend.takeDamage(5); //85, a heal would go to 105
        game.endTurn();
        game.endTurn();
        Check.isTrue("second heal works", Check.tryAction(game, m, new SpecialAction(friend)) == null);
        Check.equal("heal stops at max hp", 100, friend.getHp());

        m.takeDamage(20);
        game.endTurn();
        game.endTurn();
        Check.threw("a third heal is refused (twice per game)", Check.tryAction(game, m, new SpecialAction(m)), AbilityUnavailableException.class);
        Check.equal("and nothing was healed", 40, m.getHp());

        //self heal, on a fresh mage
        Mage self = new Mage("Self", p1);
        Check.place(field, self, 7, 0);
        self.takeDamage(25);
        GameException e = Check.tryAction(game, self, new SpecialAction(self));
        Check.isTrue("the mage can heal itself", e == null && self.getHp() == 60 - 25 + 20);
        game.endTurn();
        Check.isTrue("p2 can pass", Check.tryAction(game, enemy, new PassAction()) == null);
    }
}
