package rushhour.businesslogic;

import rushhour.model.Board;
import rushhour.model.BlockingVehicle;
import rushhour.model.Direction;
import rushhour.model.Vehicle;
import rushhour.model.Orientation;
import rushhour.model.PlayerVehicle;
import rushhour.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * A BoardService osztály tartalmazza a játék üzleti logikáját (Business Logic).
 * Ő felel a lépések szabályosságának ellenőrzéséért, az ütközések vizsgálatáért,
 * a játéktér konzolos megjelenítéséért és a győzelmi feltételek kiértékeléséért.
 */
public class BoardService {

    //A szolgáltatás egy konkrét játéktáblán (Board) dolgozik.
    private Board board;

    /**
     * A konstruktor megkapja az aktuális táblát, amin a logikát végre kell hajtani.
     */
    public BoardService(Board board) {
        this.board = board;
    }

    public Board getBoard() {
        return board;
    }


    // ==========================================
    // GYŐZELMI FELTÉTELEK
    // ==========================================

    /**
     * Ellenőrzi, hogy az 1. játékos céljárműve kijutott-e a pályáról.
     * A szabályok szerint neki a jobb szélen kell kijutnia.
     */
    public boolean winPlayer1() {
        for (Vehicle v : board.getVehicles()) {
            // Ha a jármű a játékosé, és az azonosítója mondjuk 'A'
            if (v instanceof PlayerVehicle && v.getId() == 'A') {
                // A jármű orra (kezdő oszlop + hossz - 1) eléri-e a tábla jobb szélét (width - 1)
                if (v.getPosition().getCol() + v.getLength() - 1 == board.getWidth() - 1) {
                    return true;
                }
            }
        }
        return false;
    }


    /**
     * Ellenőrzi, hogy a 2. játékos (vagy gépi ellenfél) céljárműve kijutott-e.
     * A szabályok szerint neki a bal szélen kell kijutnia.
     */
    public boolean winPlayer2() {
        for (Vehicle v : board.getVehicles()) {
            // Ha a jármű a játékosé, és az azonosítója mondjuk 'B'
            if (v instanceof PlayerVehicle && v.getId() == 'B') {
                // A jármű hátulja (kezdő oszlop) eléri-e a tábla bal szélét (0. oszlop)
                if (v.getPosition().getCol() == 0) {
                    return true;
                }
            }
        }
        return false;
    }


    // ==========================================
    // LÉPÉSEK ÉS ÜTKÖZÉSVIZSGÁLAT (Movement & Collisions)
    // ==========================================

    /**
     * Végrehajtja a jármű léptetését, ha a szabályok engedik.
     * Mivel a Board Immutable (megváltoztathatatlan), egy sikeres lépés
     * létrehoz egy vadonatúj Board objektumot a frissített pozíciókkal.
     */
    public boolean moveVehicle(char vehicleId, Direction direction) {
        Vehicle target = null;
        // 1. Megkeressük a táblán az adott azonosítójú járművet
        for (Vehicle v : board.getVehicles()) {
            if (v.getId() == vehicleId) {
                target = v;
                break;
            }
        }

        if (target == null) {
            System.out.println("Hiba: Nem található '" + vehicleId + "' azonosítójú jármű a táblán!");
            return false;
        }

        // 2. Ellenőrizzük a szabályokat (tengely, pálya elhagyása, ütközés)
        if (!canMove(target, direction)) {
            return false; // Ha nem szabályos, kilépünk, nincs mozgás
        }

        // 3. Ha ide eljutottunk, a lépés érvényes!
        // Defenzív másolással készítünk egy új járműlistát az új koordinátákkal
        List<Vehicle> newVehicles = new ArrayList<>();
        Position newPos = target.getPosition().getNeighbor(direction);

        for (Vehicle v : board.getVehicles()) {
            if (v.getId() == vehicleId) {
                // Az elmozdított járműből egy újat csinálunk az új koordinátával
                if (v instanceof PlayerVehicle) {
                    newVehicles.add(new PlayerVehicle(v.getId(), newPos, v.getLength(), v.getOrientation()));
                } else {
                    newVehicles.add(new BlockingVehicle(v.getId(), newPos, v.getLength(), v.getOrientation()));
                }
            } else {
                // A többi jármű érintetlen marad (csak átmásoljuk a listába)
                newVehicles.add(v);
            }
        }

        // 4. Kicseréljük a régi Board-ot az újra a memóriában (Snapshot / Pillanatkép minta)
        this.board = new Board(board.getWidth(), board.getHeight(), newVehicles);
        return true;
    }

    /**
     * Ez a metódus megvizsgálja, hogy egy adott jármű elmozdítható-e a megadott irányba.
     * Kiszűri a rossz tengelyen való mozgást, a pályáról való lelépést, és az ütközéseket.
     */
    public boolean canMove(Vehicle vehicle, Direction direction) {

        // 1. Tengely (Orientáció) ellenőrzése
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            if (direction != Direction.LEFT && direction != Direction.RIGHT) {
                System.out.println("Hiba: Vízszintes jármű nem mozoghat fel vagy le!");
                return false;
            }
        } else if (vehicle.getOrientation() == Orientation.VERTICAL) {
            if (direction != Direction.UP && direction != Direction.DOWN) {
                System.out.println("Hiba: Függőleges jármű nem mozoghat jobbra vagy balra!");
                return false;
            }
        }

        // Kiszámoljuk az autó "orrának" (vagy hátuljának) a koordinátáját,
        // attól függően, merre akar lépni.
        int targetRow = vehicle.getPosition().getRow();
        int targetCol = vehicle.getPosition().getCol();

        if (direction == Direction.UP) targetRow--;
        if (direction == Direction.DOWN) targetRow += vehicle.getLength();
        if (direction == Direction.LEFT) targetCol--;
        if (direction == Direction.RIGHT) targetCol += vehicle.getLength();


        // 2. Pályaelhagyás ellenőrzése
        if (targetRow < 0 || targetRow >= board.getHeight() ||
                targetCol < 0 || targetCol >= board.getWidth()) {
            System.out.println("Hiba: A jármű nem hagyhatja el a pályát!");
            return false;
        }

        // 3. Ütközésvizsgálat (Collision detection)
        for (Vehicle v : board.getVehicles()) {
            if (v.getId() == vehicle.getId()) continue; // Önmagával nyilván nem ütközhet

            int vr = v.getPosition().getRow();
            int vc = v.getPosition().getCol();
            int vl = v.getLength();

            if (v.getOrientation() == Orientation.HORIZONTAL) {
                // Ha a másik autó vízszintes
                if (targetRow == vr && targetCol >= vc && targetCol < vc + vl) {
                    System.out.println("Hiba: Ütközés a(z) '" + v.getId() + "' járművel!");
                    return false;
                }
            } else {
                // Ha a másik autó függőleges
                if (targetCol == vc && targetRow >= vr && targetRow < vr + vl) {
                    System.out.println("Hiba: Ütközés a(z) '" + v.getId() + "' járművel!");
                    return false;
                }
            }
        }

        return true;
    }


    // ==========================================
    // GÉPI ELLENFÉL LOGIKÁJA (AI)
    // ==========================================

    /**
     * A gépi ellenfél véletlenszerűen választ egy figurát és egy irányt.
     * Ezt addig ismétli, amíg nem talál egy érvényes lépést.
     */
    public void doMachineMove() {
        // Létrehozunk egy másolatot a járművekről, hogy megkeverhessük őket
        List<Vehicle> shuffledVehicles = new ArrayList<>(board.getVehicles());
        java.util.Collections.shuffle(shuffledVehicles); // Véletlenszerű sorrend

        // Végigmegyünk a megkevert járműveken
        for (Vehicle v : shuffledVehicles) {

            // Az irányokat is megkeverjük
            List<Direction> dirs = new ArrayList<>(List.of(Direction.values()));
            java.util.Collections.shuffle(dirs);

            for (Direction dir : dirs) {
                // Ha a kiválasztott jármű az adott irányba érvényesen tud lépni
                if (canMove(v, dir)) {
                    // Végrehajtjuk a lépést
                    moveVehicle(v.getId(), dir);
                    System.out.println("A gép lépett: " + v.getId() + " -> " + dir);
                    return; // Kilépünk a metódusból, hiszen a gép lépett egyet
                }
            }
        }
        System.out.println("A gép nem talált érvényes lépést (Passz).");
    }



    // ==========================================
    // MEGJELENÍTÉS (UI)
    // ==========================================

    /**
     * Megjeleníti a játéktáblát a parancssorban (CLI UI).
     */
    public void printBoard() {
        System.out.println("\n=== RUSH HOUR JÁTÉKTÁBLA ===");
        int w = board.getWidth();
        int h = board.getHeight();

        // 1. Létrehozunk egy üres rácsot (mátrixot), és feltöltjük '.' pontokkal
        char[][] grid = new char[h][w];
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                grid[r][c] = '.';
            }
        }

        // 2. Rátesszük a járműveket a rácsra
        for (Vehicle v : board.getVehicles()) {
            int row = v.getPosition().getRow();
            int col = v.getPosition().getCol();
            int len = v.getLength();
            char id = v.getId();

            for (int i = 0; i < len; i++) {
                // Ha vízszintes, az oszlophoz adunk, ha függőleges, a sorhoz
                if (v.getOrientation() == Orientation.HORIZONTAL) {
                    if (col + i < w) grid[row][col + i] = id;
                } else {
                    if (row + i < h) grid[row + i][col] = id;
                }
            }
        }

        // 3. Kiírjuk a rácsot a konzolra
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                System.out.print("[" + grid[r][c] + "]");
            }
            System.out.println(); // Új sor
        }
        System.out.println("============================\n");
    }

}