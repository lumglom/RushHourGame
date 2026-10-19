package rushhour.model;

/**
 * A PlayerVehicle a játékosok által irányított, kiemelt céljárműveket (Hero Car) jelöli.
 * Örököl a Vehicle ősosztályból (kiterjeszti azt)
 */


public class PlayerVehicle extends Vehicle {

    /**
     * A konstruktor a 'super' kulcsszóval hívja meg a Vehicle ősosztály konstruktorát
     * és átadja neki az összes szükséges adatot
     */
    public PlayerVehicle(char id, Position position, int length, Orientation orientation) {
        super(id, position, length, orientation);
    }

    //Később, ha a PlayerVehicle-nek lenne valami extra tulajdonsága
    //Pl saját kijáratának a koordinátája, azt ide lehetne beírni.


}
