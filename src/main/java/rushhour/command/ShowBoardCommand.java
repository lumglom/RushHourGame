package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.EnumSet;
import java.util.regex.Matcher;

/**
 * A ShowBoardCommand felelős a játéktábla aktuális állapotának konzolos megjelenítéséért.
 */
public class ShowBoardCommand extends Command {

    // JAVÍTVA: Kis 'h' betű, hogy pontosan egyezzen az osztály nevével
    public ShowBoardCommand() {
        super(
                "Pálya megjelenítése (show)",
                "^show$", // Csak a "show" szót fogadja el
                // Fázisok: Ezt a SETUP és PLAYING fázisban is le lehet futtatni!
                EnumSet.of(GamePhase.SETUP, GamePhase.PLAYING)
        );
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        // ellenőrizzük, hogy van-e egyáltalán betöltve pálya
        if (state.getBoardService() != null) {
            state.getBoardService().printBoard(); // Szólunk a szerviznek, hogy rajzoljon
        } else {
            System.out.println("Hiba: még nincs betöltve pálya!");
        }
    }

}