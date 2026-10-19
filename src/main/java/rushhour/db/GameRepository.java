package rushhour.db;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import rushhour.model.*;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

/**
 * A GameRepository osztály felelős az adatbázis és a fájlkezelés műveleteiért
 * Jelenleg a pályák a JSON fájlból történő betöltését végzi.
 */

public class GameRepository {

    /**
    *Betölt egy pályát a megadott JSON fájl elérési útjából.
     * @param filePath A beolvasandó JSON fájl neve / elérési útja
     * @return Egy új Board objektum, vagy null, ha hiba történt.
    */

    public Board loadBoardFromJson(String filePath) {
        //A try-with-resources blokk gondoskodik róla, hogy a fájlt biztosan lezárjuk a végén.

        try (FileReader reader = new FileReader(filePath)) {

            //1. JSON fájl beolvasása és átalakítása belső Gson objektummá
            JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();

            //2. A pálya méreteinek kinyerése
            int width = jsonObject.get("width").getAsInt();
            int height = jsonObject.get("height").getAsInt();

            //3. A járművek (vehicles) tömbjének feldolgozása
            JsonArray vehiclesArray = jsonObject.getAsJsonArray("vehicles");
            List<Vehicle> vehicles = new ArrayList<>();

            for (JsonElement element : vehiclesArray) {
                JsonObject vehicleObj = element.getAsJsonObject();

                //Kinyerjük a primitív adatokat a JSON mezőkből
                String type = vehicleObj.get("type").getAsString();
                char id = vehicleObj.get("id").getAsString().charAt(0);
                int row = vehicleObj.get("row").getAsInt();
                int col = vehicleObj.get("col").getAsInt();
                int length = vehicleObj.get("length").getAsInt();
                // A Stringet átalakítjuk a mi Java Enumunkká (HORIZONTAL vagy VERTICAL)
                Orientation orientation = Orientation.valueOf(vehicleObj.get("orientation").getAsString());

                Position pos = new Position(row, col);

                // Polimorfizmus: A JSON 'type' mezője alapján döntjük el, milyen objektumot hozunk létre
                if ("PLAYER".equals(type)) {
                    vehicles.add(new PlayerVehicle(id, pos, length, orientation));
                } else {
                    vehicles.add(new BlockingVehicle(id, pos, length, orientation));
                }
            }

            // 4. Létrehozzuk és visszaadjuk a kész táblát az adatokból
            return new Board(width, height, vehicles);

        } catch (Exception e) {
            System.out.println("Hiba a fájl betöltésekor: " + e.getMessage());
            return null;
        }
    }
}







