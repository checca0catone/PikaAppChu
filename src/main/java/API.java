import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class API {
    private final HttpClient client;
    private final String baseURL = "https://pokeapi.co/api/v2/";

    public API() {
        this.client = HttpClient.newHttpClient();
    }

    public Pokemon fetchPokemon(String query) throws IOException, InterruptedException {
        String cleanQuery = query.trim().toLowerCase();
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(baseURL + "pokemon/" + cleanQuery))
                .build();

        HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Errore HTTP " + response.statusCode() + " per '" + cleanQuery + "'");
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        int id = json.get("id").getAsInt();
        String name = json.get("name").getAsString();

        JsonArray typesArray = json.getAsJsonArray("types");
        String type1 = null;
        String type2 = null;

        for (int i = 0; i < typesArray.size(); i++) {
            JsonObject typeEntry = typesArray.get(i).getAsJsonObject();
            int slot = typeEntry.get("slot").getAsInt();
            String typeName = typeEntry.getAsJsonObject("type").get("name").getAsString();

            if (slot == 1) {
                type1 = typeName;
            } else if (slot == 2) {
                type2 = typeName;
            }
        }

        return new Pokemon(id, name, type1, type2);
    }
}