package rushhour.businesslogic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rushhour.model.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A BoardService üzleti logikáját ellenőrző JUnit5 tesztosztály.
 */
class BoardServiceTest {

    private BoardService boardService;

    @BeforeEach
    void setUp() {
        // Minden teszt előtt létrehozunk egy tiszta 6x6-os tesztpályát 2 autóval
        List<Vehicle> vehicles = new ArrayList<>();
        // 'A' autó (Játékos 1) vízszintesen a 2. sorban
        vehicles.add(new PlayerVehicle('A', new Position(2, 2), 2, Orientation.HORIZONTAL));
        // 'X' akadály függőlegesen a 0. sor 4. oszlopában
        vehicles.add(new BlockingVehicle('X', new Position(0, 4), 3, Orientation.VERTICAL));

        Board board = new Board(6, 6, vehicles);
        boardService = new BoardService(board);
    }

    @Test
    void testValidMove() {
        // Az 'A' autó balra mozoghat
        assertTrue(boardService.canMove(boardService.getBoard().getVehicles().get(0), Direction.LEFT));
        // Végre is hajtjuk
        assertTrue(boardService.moveVehicle('A', Direction.LEFT));
        // Ellenőrizzük, hogy tényleg elmozdult-e (2,2-ből 2,1 lett)
        assertEquals(1, boardService.getBoard().getVehicles().get(0).getPosition().getCol());
    }

    @Test
    void testInvalidAxisMove() {
        // Az 'A' autó vízszintes, nem mozoghat UP (fel)
        assertFalse(boardService.canMove(boardService.getBoard().getVehicles().get(0), Direction.UP));
        assertFalse(boardService.moveVehicle('A', Direction.UP));
    }

    @Test
    void testCollisionMove() {
        // Az 'A' autó jobbra (RIGHT) mozogna, de ott van az 'X' akadály
        assertFalse(boardService.canMove(boardService.getBoard().getVehicles().get(0), Direction.RIGHT));
        assertFalse(boardService.moveVehicle('A', Direction.RIGHT));
    }

    @Test
    void testOutOfBoundsMove() {
        // Az 'X' akadályt feltoljuk a pálya tetejéről (UP)
        assertFalse(boardService.canMove(boardService.getBoard().getVehicles().get(1), Direction.UP));
    }

    @Test
    void testPlayer1WinCondition() {
        // Direkt egy olyan pályát csinálunk, ahol az 'A' a jobb szélen van
        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(new PlayerVehicle('A', new Position(2, 4), 2, Orientation.HORIZONTAL)); // 4. oszlop + 2 hossz = 6. oszlop (kijárat)
        BoardService winService = new BoardService(new Board(6, 6, vehicles));

        assertTrue(winService.winPlayer1());
    }

    @Test
    void testPlayer2WinCondition() {
        // Direkt egy olyan pályát csinálunk, ahol a 'B' a bal szélen van
        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(new PlayerVehicle('B', new Position(3, 0), 2, Orientation.HORIZONTAL)); // 0. oszlop (bal kijárat)
        BoardService winService = new BoardService(new Board(6, 6, vehicles));

        assertTrue(winService.winPlayer2());
    }

    @Test
    void testMoveNonExistentVehicle() {
        // Ha egy olyan autót akarunk mozgatni, ami nincs a táblán (pl. 'Q')
        assertFalse(boardService.moveVehicle('Q', Direction.UP));
    }

    @Test
    void testMachineMoveExecution() {
        // A gép lépésének letesztelése. Mivel véletlenszerű,
        // itt csak azt ellenőrizzük, hogy lefut-e hiba (kivétel) nélkül.
        assertDoesNotThrow(() -> {
            boardService.doMachineMove();
        });
    }

    @Test
    void testPrintBoardExecution() {
        // A pályarajzoló UI metódus tesztelése. Szintén sok sort lefed.
        assertDoesNotThrow(() -> {
            boardService.printBoard();
        });
    }

}