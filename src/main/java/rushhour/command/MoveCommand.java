package rushhour.command;

import rushhour.model.Direction;
import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.EnumSet;
import java.util.regex.Matcher;

/**
 * A MoveCommand felelős a járművek mozgatására kiadott parancsok értelmezéséért.
 * Támogatja az egy- és többmezős ("hosszú") lépéseket is.
 */
public class MoveCommand extends Command {

    public MoveCommand() {
        super(
                "Lépés (move <id> <irány> [lépésszám])",
                // A 3. csoport (?:\s+(\d+))? opcionális: ha nincs megadva, 1 mezőt lép
                "^move\\s+([a-zA-Z0-9])\\s+(UP|DOWN|LEFT|RIGHT)(?:\\s+(\\d+))?$",
                EnumSet.of(GamePhase.PLAYING)
        );
    }

    @Override
    public void apply(GameState state, Matcher matcher) {

        // 1. Kinyerjük a jármű azonosítóját, az irányt és az opcionális lépésszámot
        char vehicleId = matcher.group(1).charAt(0);
        Direction direction = Direction.valueOf(matcher.group(2));
        int steps = (matcher.group(3) != null) ? Integer.parseInt(matcher.group(3)) : 1;

        if (steps <= 0) {
            System.out.println("Hiba: A lépésszámnak legalább 1-nek kell lennie!");
            return;
        }

        // 2. Egymás után annyiszor léptetünk 1 mezőt, amennyit a játékos kért
        int movedSteps = 0;
        for (int i = 0; i < steps; i++) {
            boolean success = state.getBoardService().moveVehicle(vehicleId, direction);
            if (!success) {
                break; // Ha ütközés vagy pályaszél miatt nem tud tovább menni, megállunk
            }
            movedSteps++;

            // Ha közben valamelyik céljármű elérte a kijáratot, azonnal megállítjuk a csúszást
            if (state.getBoardService().winPlayer1() || state.getBoardService().winPlayer2()) {
                break;
            }
        }

        // 3. Csak akkor rajzolunk táblát és adjuk át a kört a gépnek, ha legalább 1 mezőt mozdult
        if (movedSteps > 0) {
            System.out.println("\n[TE LÉPTÉL]: " + vehicleId + " -> " + direction + " (" + movedSteps + " mező)");
            state.getBoardService().printBoard();

            if (state.getBoardService().winPlayer1()) {
                return;
            }

            // 4. Kör átadása a gépnek
            state.toggleTurn();

            if (!state.isPlayer1Turn() && state.getPhase() == GamePhase.PLAYING) {
                System.out.println("A gép gondolkodik...");
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                state.getBoardService().doMachineMove();
                state.getBoardService().printBoard();
                state.toggleTurn();
            }
        }
    }
}