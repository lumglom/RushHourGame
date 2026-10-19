package rushhour.model;

/**
 * A Vehicle egy absztrakt ősosztály, amely a pályán lévő összes jármű
 * közös tulajdonságait és viselkedését írja le.
 */

public abstract class Vehicle {
    // egyedi azonosító karakter (Pl 'A' a hősnek, '0' egy akadálynak)
    private final char id;

    //A jármű hossza mezőkben kifejezve (általában 2 vagy 3)
    private final int length;

    //A jármű tengelye (HORIZONTAL vagy VERTICAL)
    private final Orientation orientation;


    //A jármű aktuális helyzete a táblán (bal felső/legszélső pontja)
    //Ez NEM final, mert a mozgás során ez az egyetlen adat, ami változni fog!
    private Position position;

    /**
     * Konstruktor a közös adatok beállításához
     */

    public Vehicle(char id, Position position, int length, Orientation orientation) {
        this.id = id;
        this.position = position;
        this.length = length;
        this.orientation = orientation;
    }



    //getterek és setterek

    public char getId() {
        return id;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public Position getPosition() {
        return position;
    }



    /**
     * Ez a metódus teszi lehetővé, hogy a jármű arrébb csússzon a pályán.
     * Kap egy új Position objektumot, és lecseréli a régit.
     */
    public void setPosition(Position position) {
        this.position = position;
    }

}
