package character;

import exception.GameException;
import game.Game;
import game.Player;

//owner: Role 3 (archer): James Whiting
//archer: ranged fighter, special is power shot (35 damage, range 3, then a cooldown)
public class Archer extends GameCharacter{

    //fields
    public static final int MAX_HP = 70;
    public static final int ATTACK = 20;
    public static final int MOVE_RANGE = 3;
    public static final int ATTACK_RANGE = 3;
    public static final int POWER_SHOT_DAMAGE = 35;
    public static final int POWER_SHOT_RANGE = 3;
    public static final int COOLDOWN_TURNS = 3;    // Counts down to 2 at the end of the turn it is used, then to 1 and 0 at the end of the next two turns, then becomes available.
    private int cooldown; //turns left before power shot is back, 0 = ready

    //constructor
    public Archer(String name, Player owner){
        super(name, owner, MAX_HP, ATTACK, MOVE_RANGE, ATTACK_RANGE);
    }

    //35 damage to an enemy in a straight clear line, up to 3 squares, then starts the cooldown
    @Override
    public String useSpecial(Game game, GameCharacter target) throws GameException{
        if (!this.canUseSpecial()) { return "Special Unavailable"; }
        if (!this.canAttack()) { return "Unable To Attack Target"; }
        throw new UnsupportedOperationException("TODO (Role 3): check damage and cooldown");
        target.takeDamage(Power_Shot_Damage);
        this.cooldown = COOLDOWN_TURNS;        // turn will then end and cooldown will count down to 2. Archer must wait 2 more turns before being able to use it again.
    }

    //Check enemy, in line, isLineClear, and in range.
    public boolean canAttack(Game game, GameCharacter target) {
        if (this.owner == target.getOwner()) { return false; }    //if not enemy, false
        if (!game.getBattlefield.isLineClear(this.position, target.getPosition())) { return false; }    //if not in clear line, false
        if (this.position.distanceTo(target.getPosition()) > POWER_SHOT_RANGE) { return false; }   //if not in range, false
        return true;
    }

    @Override
    public boolean canUseSpecial(){
        return (this.cooldown <= 0);
    }

    //counts the cooldown down when the owner's turn ends
    @Override
    public void endTurn(){
        this.cooldown--;
        if (this.cooldown < 0) { this.cooldown = 0; }
    }

    @Override
    public boolean specialNeedsTarget(){
        return true;
    }

    @Override
    public String getSpecialName(){
        return "Power Shot";
    }

    @Override
    public String getType(){
        return "Archer";
    }

    @Override
    public char getLetter(){
        return 'A';
    }

    //getters
    public int getCooldown(){
        return cooldown;
    }
}
