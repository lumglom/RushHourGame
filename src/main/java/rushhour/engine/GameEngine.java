package rushhour.engine;

import rushhour.businesslogic.BoardService;
import rushhour.command.Command;
import rushhour.command.CommandRegistry;
import rushhour.db.HighScoreRepository;
import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.List;
import java.util.Scanner;

/**
 * A GameEngine osztály a programunk motorja. Felhasználói interakciókat kezel, megfelelő parancsokat hív meg (Command)
 * aktuális játékállapot alapján.
 *
 * A runnable interfész megvalósítása miatt önálló folyamatként is indítható.
 */
public class GameEngine implements Runnable {

    // konzolos beolvasáshoz használt scanner objektum
    private final Scanner scanner = new Scanner(System.in);

    // a játék teljes aktuális állapotát tartalmazó objektum, melyik fázisban vagyunk
    private final GameState state;

    // Összes elérhető parancsot, pl. move vagy save command, tartalmazó lista
    private final List<Command> commands;

    /**
     * A motort nem magában hozzuk létre, hanem kap egy már létező játékállapotot - gamestate
     * @param state - A játék kiinduló állapota
     */
    public GameEngine(GameState state) {
        this.state = state;

        // commandregistry-ből elkérjük az összes rendszerbe regisztrált parancsot,
        // így a motor tudni fogja, miket lehet begépelni
        this.commands = new CommandRegistry().getAllCommands();
    }

    /**
     * A program fő belépési és futási pontja. A start() vagy run() hívásakor indul el.
     */
    @Override
    public void run() {
        System.out.println("A Rush Hour Game Engine elindult.");
        System.out.println("Jelenlegi fázis: " + state.getPhase());

        // fő ciklus, addig fut, amíg pl. egy exitcommand le nem állítja
        while (!state.isExitRequested()) {

            // 1. megmutatjuk a játékosnak, hogy az adott fázisban miket gépelhet be
            showPossibleCommands();

            // 2. várjuk a felhasználó parancsát a parancssorban
            System.out.print("> ");
            String input = scanner.nextLine().trim();

            // 3. összekötjük a begépelt parancsot a listában találhatóval
            Command matching = findMatchingCommand(input);

            // ha nincs ilyen parancs az adott fázisban
            if (matching == null) {
                System.out.println("Érvénytelen parancs. Próbálja újra!");
                continue;
            }

            // 4. A parancs végrehajtása. (polimorfizmus: nem tudjuk pontosan melyik parancs,
            // de mindnek van apply() metódusa az ősosztály/interfész miatt.
            // Itt adjuk át a játékállapotot és a regex Matcher-t a parancsnak, ami módosítja az állapotot)
            matching.apply(state, matching.match(input));

            // 5. Minden sikeres lépés után leellenőrizzük, hogy valaki nyert-e már
            autoDetectEndofGame();
        }

        // ha a while ciklus véget ért (kilépés történt)
        System.out.println("A játék befejeződött.");
    }

    /**
     * Játék vége (győzelem) ellenőrzése minden parancs után.
     * Ha valaki nyert, bekéri a nevét és elmenti a H2 adatbázisba.
     */
    private void autoDetectEndofGame() {
        // Ha már vége van a játéknak, nem vizsgáljuk újra
        if (state.getPhase() == GamePhase.GAME_ENDED) return;

        // Ha valamiért nincs betöltve a pálya, kilépünk.
        if (state.getBoardService() == null) return;

        // Elkérjük a BoardService-t, ami az üzleti logikát tartalmazza.
        BoardService bs = state.getBoardService();
        boolean gameWon = false;

        // Győzelmi feltételek ellenőrzése
        if (bs.winPlayer1()) {
            System.out.println("\nAZ 1. JÁTÉKOS NYERT! A jármű kijutott a pályáról.");
            gameWon = true;
        } else if (bs.winPlayer2()) {
            System.out.println("\nA 2. JÁTÉKOS NYERT! A jármű kijutott a pályáról.");
            gameWon = true;
        }

        if (gameWon) {
            // Átállítjuk a program állapotát GAME_ENDED fázisba.
            state.setPhase(GamePhase.GAME_ENDED);

            // Bekérjük a nyertes nevét a konzolon az adatbázis-mentéshez
            System.out.print("Kérlek, add meg a nyertes nevét a dicsőséglistához: ");
            String winnerName = scanner.nextLine().trim();
            if (winnerName.isEmpty()) {
                winnerName = "Ismeretlen Játékos";
            }

            // Elmentjük a H2 adatbázisba a HighScoreRepository segítségével
            HighScoreRepository repo = new HighScoreRepository();
            repo.saveWin(winnerName);
            System.out.println("Győzelem sikeresen elmentve a H2 adatbázisba!");

            // Kiíratjuk a friss ranglistát
            repo.printHighScores();
        }
    }

    // Konzolra listázzuk azokat a parancsokat, amiket a jelenlegi fázisban használni lehet.
    private void showPossibleCommands() {
        System.out.println();
        System.out.println("Fázis: " + state.getPhase());
        System.out.println("Elérhető parancsok: ");

        // java stream API használata a lista szűrésére és kiíratására
        commands.stream()
                // csak azokat engedjük át a szűrőn, amik az aktuális fázisban érvényesek
                .filter(cmd -> cmd.isApplicableInPhase(state.getPhase()))
                // Amik átjutottak, azoknak kiírjuk a nevét/szintaxisát.
                .forEach(cmd -> System.out.println(" - " + cmd.getName()));
    }

    /**
     * Végigmegy az összes regisztrált parancson, megkeresi amelyik:
     * 1. használható a jelenlegi fázisban
     * 2. Szövegesen - reguláris kifejezéssel - regex illeszkedik a felhasználó által begépelt szövegre
     * @param input A felhasználó által a konzolba gépelt szöveg
     * @return A megtalált Command objektum vagy null, ha nincs egyezés.
     */
    private Command findMatchingCommand(String input) {
        for (Command cmd : commands) {
            if (cmd.isApplicableInPhase(state.getPhase()) && cmd.match(input) != null) {
                return cmd; // Visszaadjuk az első parancsot, amire igazak a feltételek.
            }
        }
        return null; // Ha a ciklus végigment és nem talált semmit.
    }
}