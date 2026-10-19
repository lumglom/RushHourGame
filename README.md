# Rush Hour Game (Java CLI)

Ez a projekt egy klasszikus **Rush Hour (Csúcsforgalom)** logikai társasjáték Java nyelven írt, parancssoros (CLI) megvalósítása. A program egyetemi beadandó feladatként készült.

## Főbb funkciók és technológiák
* **Tiszta OOP Architektúra:** Enkapszuláció, polimorfizmus, kompozíció és "Snapshot" alapú immutábilis állapotkezelés.
* **Command Pattern:** A felhasználói interakciók rugalmas, Regex-alapú feldolgozása és fázis-jogosultságok kezelése.
* **Dinamikus Pályabetöltés:** A játéktér és a járművek beolvasása külső `JSON` fájlból a Google **Gson** könyvtár segítségével (így tetszőleges NxM méretű pálya játszható).
* **Beágyazott Adatbázis (High Score):** A nyertesek statisztikájának perzisztens tárolása egy lokális **H2 relációs adatbázisban** (JDBC - SQL MERGE és SELECT utasításokkal).
* **Gépi ellenfél (AI):** Egy egyszerű algoritmus, amely a játékos köre után véletlenszerű, de a játékszabályoknak szigorúan megfelelő (ütközésvizsgált) lépést hajt végre a pályán.


A program belépési pontja a rushhour.Main osztály.

Játék közben elérhető parancsok:

    show - A játéktábla aktuális állapotának mátrixos kirajzolása.

    move <id> <irány> - Egy adott jármű mozgatása (pl. move A RIGHT). Irányok: UP, DOWN, LEFT, RIGHT.

    highscore - A dicsőséglista (legtöbb győzelmet elérő játékosok) lekérdezése a H2 adatbázisból.

    exit - Biztonságos kilépés a programból.


## Futtatás és Parancsok
A projekt **Maven** alapú. Fordítás és csomagolás az alábbi paranccsal lehetséges:
```bash
mvn clean install
