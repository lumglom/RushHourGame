package rushhour;

import rushhour.businesslogic.BoardService;
import rushhour.db.GameRepository;
import rushhour.engine.GameEngine;
import rushhour.model.*;

import java.util.List;

/**
 * A program belépési pontja.
 *
 * Feladata:
 * - létrehozza a játékállapotot
 * - beállítja a kezdő fázist
 * - betölti a pályát fájlból (vagy hiányzó fájl esetén beégetett alapértelmezett pályát használ)
 * - elindítja a játékmotort
 */
public class Main {

    public static void main(String[] args) {

        // A játék aktuális állapotának létrehozása
        GameState state = new GameState();

        // Kezdő fázis
        state.setPhase(GamePhase.PLAYING);

        // --- FÁJL BEOLVASÁSA ---
        GameRepository repo = new GameRepository();
        Board board = repo.loadBoardFromJson("default_board.json");

        // Ha nincs meg vagy hibás a JSON fájl, beégetett alapértelmezett pályán indulunk
        if (board == null) {
            System.out.println("Figyelem: A bemeneti fájl nem található, alapértelmezett pálya betöltése...");
            board = new Board(12, 6, List.of(
                    new PlayerVehicle('A', new Position(2, 0), 2, Orientation.HORIZONTAL),
                    new PlayerVehicle('B', new Position(3, 10), 2, Orientation.HORIZONTAL),
                    new BlockingVehicle('X', new Position(1, 5), 3, Orientation.VERTICAL)
            ));
        }

        // Beadjuk a betöltött (vagy tartalék) táblát az üzleti logikának, a logikát pedig a State-nek
        state.setBoardService(new BoardService(board));
        // -------------------------------------

        // Játékmotor létrehozása és indítása
        GameEngine engine = new GameEngine(state);
        engine.run();

        System.out.println("Program terminated.");
    }
}