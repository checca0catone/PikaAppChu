import java.io.IOException;
import java.sql.SQLException;

import static java.lang.IO.println;
import static java.lang.IO.readln;

void main() throws InterruptedException {
    Database db = new Database();
    API api = new API();

    try {
        db.init();
    } catch (SQLException e) {
        System.err.println("Errore inizializzazione DB: " + e.getMessage());
        return;
    }

    while (true) {
        String input = readln("Inserisci nome o ID Pokémon (o 'esci'): ");
        if (input == null) {
            break;
        }
        String trimmed = input.trim();
        if (trimmed.equalsIgnoreCase("esci")) {
            break;
        }
        if (trimmed.isEmpty()) {
            continue;
        }

        try {
            Pokemon pokemon = db.findPokemon(trimmed);
            if (pokemon != null) {
                println("[Da DB locale] " + pokemon);
            } else {
                pokemon = api.fetchPokemon(trimmed);
                db.savePokemon(pokemon);
                println("[Da PokéAPI e salvato in DB] " + pokemon);
            }
        } catch (SQLException e) {
            System.err.println("Errore database: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Errore rete / ricerca: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            break;
        }
    }
}