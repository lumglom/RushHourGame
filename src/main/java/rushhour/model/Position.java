package rushhour.model;

/**
 * A Position osztály egy 2D-s koordinátát (sor és oszlop) reprezentál a játéktáblán.
 * A játékmotor belső logikája ezt használja a betű-szám (pl. a1, b2)
 * formátum helyett, mert a mátrixokkal könnyebb számolni.
 */


public class Position {

    //sor és oszlop koordináták
    private final int row;
    private final int col;

    /**
     * Konstruktor a pozíció létrehozásához.
     * @param row Sor indexe (0-tól indulva)
     * @param col Oszlop idexe (0-tól indulva
     */
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    //getterek a koordináták olvasásához (enkapszuláció)
    public int getRow() {
        return row;
    }


    public int getCol() {
        return col;
    }

/**
 * Ez egy nagyon hasznos segédmetódus a jövőre nézve!
 * Megmondja, hogy mi lenne az új pozíció, ha ebbe az irányba lépnénk.
 */
    public Position getNeighbor(Direction direction) {
        switch (direction) {
            case UP: return new Position(row - 1, col);
            case DOWN: return new Position(row + 1, col);
            case LEFT: return new Position(row, col - 1);
            case RIGHT: return new Position(row, col + 1);
            default: return this; // ha valamiért nincs irány (nem fordulhat elő)
        }

    }

}

