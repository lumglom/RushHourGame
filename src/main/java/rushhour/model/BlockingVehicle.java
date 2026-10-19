package rushhour.model;

/**
 * A BlockingVehicle a pályán lévő semleges, akadályozó járműveket (teherautók, kocsik) jelöli.
 * Szintén a Vehicle ősosztályból örököl.
 */

public class BlockingVehicle extends Vehicle {


    /**
     * Konstruktor, ami a 'super'-en keresztül inicializálja az ősosztályt.
     */

    public BlockingVehicle(char id, Position position, int length, Orientation orientation) {
        super(id, position, length, orientation);

    }
}
