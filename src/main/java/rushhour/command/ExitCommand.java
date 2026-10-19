package rushhour.command;


import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.EnumSet;
import java.util.regex.Matcher;


/**
 * Az ExitCommand felelős a játékból való biztonságos kilépésért.
 * Örököl a Command ősosztályából, ezáltal megvalósítja annak sablonját.
 */

public class ExitCommand extends Command {

    /**
     * A konstruktorban meghívjuk az ősosztály (super) konstruktorát
     * Átadjuk a nevet, a Regex mintát és az engedélyezett fázisokat.
     */

    public ExitCommand() {
        super(
                "Kilépés (exit)", // A parancs ember által olvasható neve
                "^exit$", // REGEX: szigorúan csak az "exit" szót fogadja el (a ^ a sor elejét, a $ a végét jelenti)
                EnumSet.allOf(GamePhase.class) //Fázisok: EZ a parancs bármelyik fázisban futtatható
        );

    }


    /**
     * A konkrét végrehajtási logika (az ősosztály absztrakt metódusának felüldefiniálása)
     *
     * @param state   A játék aktuális állapota
     * @param matcher A Regex illeszkedését tartalmazó objektum(itt most nem kell belőle adat)
     */

    @Override
    public void apply(GameState state, Matcher matcher) {
        //Átállítjuk a GameState-ben a kilépési kérelmet igazra
        //Ennek hatására a GameEngine while(!=state.isExitRequested()) ciklusa meg fog állni.
        state.setExitRequested(true);
        System.out.println("Kilépés folyamatban...");

    }
}

