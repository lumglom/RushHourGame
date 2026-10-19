package rushhour;

import rushhour.businesslogic.BoardService;
import rushhour.db.GameRepository;
import rushhour.engine.GameEngine;
import rushhour.model.*;

/**
 * A program belépési pontja.
 *
 * Feladata:
 * - létrehozza a játékállapotot
 * - beállítja a kezdő fázist
 * - elindítja a játékmotort
 */
public class Main {

    public static void main(String[] args) {

        // A játék aktuális állapotának létrehozása
        GameState state = new GameState();

        // Kezdő fázis
        state.setPhase(GamePhase.PLAYING);

        // --- FÁJL BEOLVASÁSA ---
        // Létrehozzuk a repository-t, ami a fájlokat kezeli
        GameRepository repo = new GameRepository();

        // Beolvastatjuk az alapértelmezett JSON fájlt
        Board board = repo.loadBoardFromJson("default_board.json");

        if (board == null) {
            System.out.println("Kritikus hiba: Nem sikerült betölteni az alapértelmezett pályát!");
            return; // Kilépünk a programból, ha nincs pálya
        }

        // Beadjuk a betöltött táblát az üzleti logikának, a logikát pedig a State-nek
        state.setBoardService(new BoardService(board));
        // -------------------------------------

        // Játékmotor létrehozása
        GameEngine engine = new GameEngine(state);

        // Játék indítása
        engine.run();

        System.out.println("Program terminated.");
    }

}