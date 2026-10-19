package rushhour.command;

import java.util.ArrayList;
import java.util.List;


/**
 * A CommandRegistry (Parancs Regiszter) osztály felelős azért, hogy egyetlen helyen,
 * gyűjtse össze és példányosítsa a játék összes elérhető parancsát.
 */

public class CommandRegistry {

    //Egy lista, ami a Command ősosztály típusát fogadja (Polimorfizmus)
    private final List<Command> commands = new ArrayList<>();


    /**
     * A konstruktorban felvesszük a listába az összes konkrét parancsot.
     * Később, ha írsz egy MoveCOmmand-ot, azt is ide kell majd beírni (pl: commands.add(new MoveCommand()))
     */
    public CommandRegistry() {
        commands.add(new ExitCommand());
        commands.add(new ShowBoardCommand());
        commands.add(new MoveCommand());
        commands.add(new HighScoreCommand());


        //commands.add(new MoveCommand());
        //commands.add(new LoadGameCommand());
        //commands.add(new AddVehicleCommand());


        //ide jönnek majd a további parancsok

    }


    //Visszaadja a regisztrált parancsok listáját, a GameEngine ezt hívja meg induláskor.
    public List<Command> getAllCommands() {
        return commands;
    }


}
