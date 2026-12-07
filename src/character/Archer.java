package character;

import exception.AbilityUnavailableException;
import exception.GameException;
import exception.InvalidTargetException;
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
    public static final int COOLDOWN_TURNS = 2; //can't be used on the archer's next 2 turns
    private int cooldown; //turns left before power shot is back, 0 = ready

    //constructor
    public Archer(String name, Player owner){
        super(name, owner, MAX_HP, ATTACK, MOVE_RANGE, ATTACK_RANGE);
    }

    //35 damage to an enemy in a straight clear line, up to 3 squares, then starts the cooldown
    @Override
    public String useSpecial(Game game, GameCharacter target) throws GameException{
        //still on cooldown
        if(!canUseSpecial()){
            throw new AbilityUnavailableException("Power Shot is on cooldown for " + cooldown + " more turn(s).");
        }
        //no target picked
        if(target == null){
            throw new InvalidTargetException("Pick an enemy to shoot.");
        }
        //can only shoot enemies
        if(target.getOwner() == getOwner()){
            throw new InvalidTargetException("Power Shot only works on enemies.");
        }
        if(target.isEliminated()){
            throw new InvalidTargetException(target.getName() + " is already eliminated.");
        }
        //same row or column only
        if(!getPosition().isInLineWith(target.getPosition())){
            throw new InvalidTargetException(target.getName() + " isn't in a straight line (same row or column).");
        }
        if(getPosition().distanceTo(target.getPosition()) > POWER_SHOT_RANGE){
            throw new InvalidTargetException(target.getName() + " is too far away, Power Shot reaches " + POWER_SHOT_RANGE + " squares.");
        }
        //first obstacle or character in the line blocks the shot
        if(!game.getBattlefield().isLineClear(getPosition(), target.getPosition())){
            throw new InvalidTargetException("Something is blocking the shot to " + target.getName() + ".");
        }
        int before = target.getHp();
        target.takeDamage(POWER_SHOT_DAMAGE);
        //+1 because Game.endTurn() ticks it once on this same turn
        cooldown = COOLDOWN_TURNS + 1;
        int dealt = before - target.getHp();
        return getName() + " used Power Shot on " + target.getName() + " for " + dealt + " damage.";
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
