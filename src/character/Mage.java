package character;

import exception.AbilityUnavailableException;
import exception.GameException;
import exception.InvalidTargetException;
import game.Game;
import game.Player;

//owner: Role 4 (mage)
//mage: strong melee hits, special is heal (+20 to a friend within 2 squares, twice per game)
public class Mage extends GameCharacter{

    //fields
    public static final int MAX_HP = 60;
    public static final int ATTACK = 30;
    public static final int MOVE_RANGE = 2;
    public static final int ATTACK_RANGE = 1;
    public static final int HEAL_AMOUNT = 20;
    public static final int HEAL_RANGE = 2;
    public static final int MAX_HEALS = 2;
    private int healsLeft;

    //constructor
    public Mage(String name, Player owner){
        super(name, owner, MAX_HP, ATTACK, MOVE_RANGE, ATTACK_RANGE);
        this.healsLeft = MAX_HEALS;
    }

    @Override
    public boolean canUseSpecial(){
        return healsLeft > 0;
    }

    //heals a friend (or itself) within 2 squares, can't revive or go over max hp
    @Override
    public String useSpecial(Game game, GameCharacter target) throws GameException{
        //no heals left
        if(!canUseSpecial()){
            throw new AbilityUnavailableException("Heal can only be used " + MAX_HEALS + " times per game.");
        }
        //no target picked
        if(target == null){
            throw new InvalidTargetException("Pick a character to heal.");
        }
        //can only use on own characters
        if(target.getOwner() != getOwner()){
            throw new InvalidTargetException("Heal only works on your own characters.");
        }
        //can't bring back an eliminated character
        if(target.isEliminated()){
            throw new InvalidTargetException(target.getName() + " is eliminated and can't be healed.");
        }
        //doesnt allow healing at full hp bc wasted heal
        if(target.isAtFullHealth()){
            throw new InvalidTargetException(target.getName() + " already has full health.");
        }
        //within 2 squares, counting steps 
        if(getPosition().distanceTo(target.getPosition()) > HEAL_RANGE){
            throw new InvalidTargetException(target.getName() + " is too far away, heal reaches " + HEAL_RANGE + " squares.");
        }
        int before = target.getHp();
        target.heal(HEAL_AMOUNT); //heal() stops at max hp
        healsLeft--;
        int healed = target.getHp() - before;
        return getName() + " healed " + target.getName() + " for " + healed + " HP (" + healsLeft + " heals left).";
    }

    @Override
    public boolean specialNeedsTarget(){
        return true;
    }

    @Override
    public String getSpecialName(){
        return "Heal";
    }

    @Override
    public String getType(){
        return "Mage";
    }

    @Override
    public char getLetter(){
        return 'M';
    }

    //getters
    public int getHealsLeft(){
        return healsLeft;
    }
}
