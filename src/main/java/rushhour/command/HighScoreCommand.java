package rushhour.command;

import rushhour.db.HighScoreRepository;
import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.EnumSet;
import java.util.regex.Matcher;

/**
 * A HighScoreCommand felelős a ranglista megjelenítéséért a felhasználó kérésére.
 */

public class HighScoreCommand extends Command {

    public HighScoreCommand() {
        super(
                "Ranglista (highscore)",
                "^highscore$", //Csak a "highschore" szót fogadja el
                // bármelyik fázisban lekérdezhető
                EnumSet.allOf(GamePhase.class)
        );
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        // létrehozzuk a repository-t és meghívjuk rajta a kiíratást
        HighScoreRepository repo = new HighScoreRepository();
        repo.printHighScores();
    }
}
