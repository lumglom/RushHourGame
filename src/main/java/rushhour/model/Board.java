package rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * A Board osztály magát a fizikai játéktáblát reprezentálja az N x M-es méreteivel és rajta a járművekkel
 *
 * Ez az osztály szigorúan egy "Data Holder" (Adattároló) és "Immutable" - megváltoztathatatlan
 * elvek alapján készült. Ahelyett, hogy a táblán tologatnánk a bábukat, egy lépésnél
 * mindig egy teljes új Board objektumot fogunk létrehozni (Pillanatkép)
 */

public class Board {

    //A pálya oszlopainak száma (M)
    private final int width;

    //A pálya sorainak száma (N)
    private final int height;

    //kompozíció: A tábla tartalmazza a járművek listáját (Polimorf lista)
    private final List<Vehicle> vehicles;


    /**
     * Konstruktor a tábla (pillanatkép) létrehozásához
     * @Param width A pálya szélessége
     * @Param height A pálya magassága
     * @Param vehicles a Táblán lévő járművek listája
     */

    public Board(int width, int height, List<Vehicle> vehicles) {
        this.width = width;
        this.height = height;

        /**
         * Defenzív másolat:
         * Nem a paraméterben kapott listát mentjük el közvetlenül (hiszen azt kívülről valaki módosíthatná)
         * hanem csinálunk belőle egy saját, belső másolatot. */
         this.vehicles = new ArrayList<>(vehicles);
    }


    //getterek

    public int getWidth() {
        return width;
    }
    public int getHeight() {
        return height;
    }


    /**
     * Visszaadja a járművek listáját, de szigorúan csak olvasható formában.
     * Így garantáljuk az enkapszulációt: senki nem tud kívülről pl a board.getVehicles().clear()
     * hívással járműveket letörölni a tábláról
     */
    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(vehicles);
    }
}
