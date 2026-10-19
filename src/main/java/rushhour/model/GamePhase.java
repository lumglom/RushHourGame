package rushhour.model;

/**
 * A GamePhase egy felsoroló típus (enum)
 * Kizárólagos feladata, hogy definiálja a játék lehetséges életciklus-állapotait.
 */

public enum GamePhase {

    //Kezdeti, inicializálási szakasz. Pálya betöltés, előkészületek
    SETUP,


    //Az Aktív játék fázisa. Itt engedélyezettek a lépések.
    PLAYING,


    //Terminális - végső állapot. Valamelyik játékos nyert.
    GAME_ENDED


}
