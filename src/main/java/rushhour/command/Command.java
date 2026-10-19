package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *a Command egy absztrakt szülő osztály
 * megvalósítja a Command (parancs) tervezési mintát
 * Minden konkrét parancs (pl. MoveCommand, ExitCommand) ebből fog öröklődni
 */



public abstract class Command {

//reguláris kifejezés(regex) mintája, ami alapján felismerjük a parancsot
    private final Pattern pattern;


//a parancs olvasható neve (pl lépés parancs)
    private final String name;


//Egy halmaz (Set), ami tárolja, hogy ez a parancs mely fázisokban futhat le
    protected final Set<GamePhase> allowedPhases;


// Konstruktor, amit a gyerekosztályok fognak meghívni a super() kulcsszóval.
    protected Command(String name, String regex, Set<GamePhase> allowedPhases) {
        this.name = name;
        this.pattern = Pattern.compile(regex);
        this.allowedPhases = allowedPhases;
    }



/**
 * Ellenőrzi, hogy a begépelt szöveg illeszkedik-e a parancs Regex mintájára
 * @param input A felhasználó által begépelt szöveg
 * @return Egy Matcher objektum, ha van találat, egyébként null.
  */
public Matcher match(String input) {
    Matcher matcher = pattern.matcher(input);
    if (matcher.matches()) {
        return matcher;
    }
    return null;
}


/**
 * Eldönti, hogy a parancs az adott játékfázisban végrehajtható-e
 */
public boolean isApplicableInPhase(GamePhase phase) {
    return allowedPhases.contains(phase);
}



/**
 *Ez a metódus, amit minden gyerekosztálynak KÖTELEZŐ megírnia a saját logikája szerint.
 * Polimorfizmus: a GameEngine ezt hívja meg anélkül, hogy tudná, mit csinál pontosan.)
 */
public abstract void apply(GameState state, Matcher matcher);

public String getName() {
    return name;
}


/**
 * Visszaadja a Regex mintát szövegként(Pl. a segítég kiírásához)
 */
public String getSytax() {
    return pattern.pattern();
}

}
