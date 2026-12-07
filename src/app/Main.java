package app;

import game.Game;
import game.Setup;
import ui.Colors;
import ui.ConsoleUI;

//owner: Role 7 (game flow)
//starts the game: builds the default setup and hands it to the console ui
//colors and screen clearing turn on by themselves in a real terminal
//java -cp out app.Main --no-color turns them off, for consoles that show the codes as junk
public class Main{

    public static void main(String[] args){
        try{
            Game game = Setup.createDefault();
            ConsoleUI ui = new ConsoleUI(game);
            for(int i = 0; i < args.length; i++){
                if(args[i].equals("--no-color")){
                    Colors.setOn(false);
                }
            }
            ui.run();
        }catch(UnsupportedOperationException e){
            //skeleton only for now, this shows which part still needs building
            System.out.println("Not built yet: " + e.getMessage());
        }
    }
}
