package rushhour.command;

import rushhour.model.Direction;
import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.EnumSet;
import java.util.regex.Matcher;

/**
 * A MoveCommand felelős a járművek mozgatására kiadott parancsok értelmezéséért.
 */
public class MoveCommand extends Command {

    public MoveCommand() {
        super(
                "Lépés (move <id> <irány>)",
                // REGEX: move szó, szóköz, 1 betű/szám (ID), szóköz, irány (UP/DOWN/LEFT/RIGHT)
                "^move\\s+([a-zA-Z0-9])\\s+(UP|DOWN|LEFT|RIGHT)$",
                // Fázisok: Kizárólag PLAYING fázisban lehetséges a mozgás
                EnumSet.of(GamePhase.PLAYING)
        );
    }

    @Override
    public void apply(GameState state, Matcher matcher) {

        // 1. Kinyerjük a regexből a humán játékos lépését
        char vehicleId = matcher.group(1).charAt(0);
        Direction direction = Direction.valueOf(matcher.group(2));

        // 2. Szólunk a szerviznek, hogy hajtsa végre a HUMÁN lépést
        boolean success = state.getBoardService().moveVehicle(vehicleId, direction);

        if (success) {
            System.out.println("\n[TE LÉPTÉL]: " + vehicleId + " -> " + direction);
            state.getBoardService().printBoard();

            // Ha a lépésünkkel nyertünk, ne engedjük a gépet lépni!
            if (state.getBoardService().winPlayer1()) {
                return;
            }

            // 3. Átadjuk a kört a gépnek
            state.toggleTurn();

            // 4. A GÉP KÖRE KÖVETKEZIK
            if (!state.isPlayer1Turn() && state.getPhase() == GamePhase.PLAYING) {
                System.out.println("A gép gondolkodik...");

                // Pici késleltetés, hogy lehessen látni a konzolon a történéseket
                try { Thread.sleep(1500); } catch (InterruptedException e) {}

                // A gép végrehajtja a véletlenszerű lépését
                state.getBoardService().doMachineMove();
                state.getBoardService().printBoard();

                // 5. Visszaadjuk a kört a humán játékosnak
                state.toggleTurn();
            }
        }
    }
    }