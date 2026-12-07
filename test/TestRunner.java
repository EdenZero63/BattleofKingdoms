//runs every test class (spec section 14), exits with 1 if anything failed
//build and run from the repo root:
//  javac -d out-test $(find src test -name "*.java")
//  java -cp out-test TestRunner
public class TestRunner{

    public static void main(String[] args){
        InitializationTest.run();
        MovementTest.run();
        CombatTest.run();
        AbilitiesTest.run();
        InventoryTest.run();
        GameFlowTest.run();

        System.out.println();
        System.out.println(Check.getPassed() + " passed, " + Check.getFailed() + " failed");
        if(Check.getFailed() > 0){
            System.exit(1);
        }
    }
}
