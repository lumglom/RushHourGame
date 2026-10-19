package rushhour.model;

//Ezt a fájlt még létre kell hoznunk később, de előre beimportáljuk
// Hiszen a GameState-nek tudnia kell a pályáról (BoardService)

import rushhour.businesslogic.BoardService;




/**
 * A GameState osztály reprezentálja a program aktuális, futásidejű állapotát.
 * Ez egy "adatkonténer" osztály (Data Holder)
 * Felelőssége kizárólag az adatok tárolása (SRP - Single Responsibility Principle).
 * Nem tartalmaz bonyolult logikát, csak változókat, és a hozzájuk tartozó
 * Getter/Setter metódusokat az Enkapszuláció(egységbezárás) jegyében.
 */

public class GameState {


//A játék aktuális fázisa. Kezdetben SETUP, ahogy a Main.java-ban is inicializáltuk.
    private GamePhase phase = GamePhase.SETUP;




/**
 * Az üzleti logikát és magát a táblát (Board) magában foglaló szolgáltatás
 * Amikor a játékos betölt egy pályát, ez a változó fog kapni egy konkrét objektumot.
  */
    private BoardService boardService;



    /** Egy "flag" (jelző), ami megmondja a játékmotornak (GameEngine),
     *  hogy meg lett-e adva az "exit" parancs. Ha true, a while ciklus leáll.
     */
    private boolean exitRequested = false;



    /**
     * Nyilvántartja, hogy éppen kinek a köre van.
     * A szabályok szerint a humán játékos (Player 1) kezd, így alapból true
     */
    private boolean player1Turn = true;



    //Getter és setter metódusok, enkapszuláció

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public BoardService getBoardService() {
        return boardService;
    }

    public void setBoardService(BoardService boardService) {
        this.boardService = boardService;
    }


    public boolean isExitRequested() {
        return exitRequested;
    }

    public void setExitRequested(boolean exitRequested) {
        this.exitRequested = exitRequested;
    }

    public boolean isPlayer1Turn() {
        return player1Turn;
    }

    public void setPlayer1Turn(boolean player1Turn) {
        this.player1Turn = player1Turn;
    }


    //a lépés végén át tudjuk adni a kört a másik játékosnak, tagadjuk a jelenlegi értéket
    public void toggleTurn () {
        this.player1Turn = !this.player1Turn;
    }







}
