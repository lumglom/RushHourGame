# Rush Hour Game (Java CLI)

Ez a projekt a klasszikus **Rush Hour** logikai társasjáték kétszemélyes, Java 21 nyelven írt, parancssoros (CLI) megvalósítása. A program egyetemi beadandó feladatként készült (*Programozási technológiák*).

---

## Főbb funkciók

* **Tiszta OOP architektúra és tervezési minták:**
    * Egységbezárás, absztrakció, öröklődés és polimorfizmus (`Vehicle` $\rightarrow$ `PlayerVehicle`, `BlockingVehicle`).
    * **Snapshot (pillanatkép) minta és immutabilitás:** A `Board` minden érvényes lépés után új, defenzíven másolt állapotpéldányt hoz létre; a `Position` értékobjektum (VO) immutábilis.
    * **Command tervezési minta:** A felhasználói interakciók rugalmas, reguláris kifejezéseken (`Pattern`) és játékfázis-jogosultságokon (`GamePhase`) alapuló feldolgozása (`Command`, `CommandRegistry`).
* **Dinamikus pályabetöltés és tartalék pálya:** A játéktér és a járművek beolvasása külső `default_board.json` fájlból történik a **Google Gson** könyvtár segítségével (tetszőleges $N \times M$ méretű pályával). Hiányzó vagy hibás input fájl esetén a program egy beégetett alapértelmezett pályával indul el.
* **Gépi ellenfél (AI):** A humán játékos (`A` céljármű) köre után a gép (`B` céljármű) véletlenszerűen keres és hajt végre egy érvényes, ütközésvizsgált lépést.
* **Beágyazott H2 adatbázis (JDBC):** A nyertesek statisztikájának perzisztens tárolása lokális H2 relációs adatbázisban (`./data/rushhour`), SQL injection ellen védett `PreparedStatement` (`MERGE INTO`) és `SELECT` utasításokkal.
* **Automatizált tesztelés és kódminőség:**
    * **JUnit 5** és **Mockito** alapú egységtesztek (`BoardServiceTest`).
    * **JaCoCo** kódlefedettség-mérés (az üzleti logikát tartalmazó `rushhour.businesslogic` csomagban 80% feletti lefedettséggel).
    * **Checkstyle** statikus kódminőség-ellenőrzés.

---

## Csomagstruktúra

A program belépési pontja a `rushhour.Main` osztály, amely elindítja a rétegzett alkalmazást:

* `rushhour.model` – Adatmodellek, értékobjektumok és állapotkonténerek (`Board`, `Vehicle`, `PlayerVehicle`, `BlockingVehicle`, `Position`, `Orientation`, `Direction`, `GameState`, `GamePhase`).
* `rushhour.businesslogic` – Üzleti logika, szabály- és ütközésvizsgálat, győzelmi feltételek, AI lépés és konzolos táblarajzolás (`BoardService`).
* `rushhour.command` – Command minta alapú parancsfeldolgozás (`Command`, `CommandRegistry`, `MoveCommand`, `ShowBoardCommand`, `HighScoreCommand`, `ExitCommand`).
* `rushhour.engine` – A fő játékciklust és a Stream API-alapú parancsszűrést végző vezérlőmotor (`GameEngine`).
* `rushhour.db` – Perzisztencia réteg a JSON pályabetöltéshez (`GameRepository`) és a H2 adatbázis-kezeléshez (`HighScoreRepository`).

---

## Játékmenet és parancsok

* **Cél:** Az **1. játékos (humán)** az `A` jelű járművet a tábla **jobb szélére**, a **2. játékos (gép)** a `B` jelű járművet a tábla **bal szélére** igyekszik kijuttatni.
* **Szabályok:** Minden jármű csak a saját tengelye mentén (`HORIZONTAL` vagy `VERTICAL`) csúsztatható, nem léphet le a pályáról, és nem ütközhet másik járművel.

| Parancs | Példa | Leírás |
| :--- | :--- | :--- |
| `show` | `show` | A játéktábla aktuális állapotának mátrixos kirajzolása. |
| `move <id> <irány> [lépés]` | `move A RIGHT` / `move A RIGHT 3` | A megadott jármű elcsúsztatása (`UP`, `DOWN`, `LEFT`, `RIGHT`). |
| `highscore` | `highscore` | A dicsőséglista lekérdezése a H2 adatbázisból. |
| `exit` | `exit` | Biztonságos kilépés a programból. |

---

## Build, tesztelés és futtatás

A projekt **Maven** alapú (Java 21).

1. **Teljes fordítás, tesztelés és csomagolás:**
   ```bash
   mvn clean install