package ro.unibook.recipes.service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import ro.unibook.recipes.model.Ingredient;
import ro.unibook.recipes.model.Recipe;



/**
 * Clasa care gestioneaza comunicarea cu API-ul TheMealDB.
 *
 * Functionalitati:
 * - creeaza URL de cautare,
 * - face cererea HTTP,
 * - parseaza JSON cu biblioteca Gson,
 * - extrage nume, categorie, instructiuni, ingrediente.
 *
 * API-ul este sursa externa de date pentru retetele online.
 */







public class RecipeAPIService {

    private static final String API_URL =
        "https://www.themealdb.com/api/json/v1/1/search.php?s=";

    public List<Recipe> searchOnline(String query) throws IOException {
        String url = API_URL + URLEncoder.encode(query, StandardCharsets.UTF_8);
        String json = new String(java.net.URI.create(url)
                .toURL()
                .openStream()
                .readAllBytes());

        return parseJSON(json);
    }

    public List<Recipe> parseJSON(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
      
        if (!root.has("meals") || root.get("meals").isJsonNull()) {
            return new ArrayList<>();
        }

        JsonArray meals = root.getAsJsonArray("meals");
        List<Recipe> results = new ArrayList<>();

        for (JsonElement elem : meals) {
            JsonObject m = elem.getAsJsonObject();

            String name = m.get("strMeal").getAsString();
            String category = m.get("strCategory").getAsString();
            String instructions = m.get("strInstructions").getAsString();

            Recipe recipe = new Recipe(name, category, instructions);


            for (int i = 1; i <= 20; i++) {
                String ingNameKey = "strIngredient" + i;
                String measureKey = "strMeasure" + i;

                if (!m.has(ingNameKey) || m.get(ingNameKey).isJsonNull()) continue;

                String ingName = m.get(ingNameKey).getAsString().trim();
                if (ingName.isEmpty()) continue;

                String measure = "";
                if (m.has(measureKey) && !m.get(measureKey).isJsonNull()) {
                    measure = m.get(measureKey).getAsString().trim();
                }

                recipe.addIngredient(new Ingredient(ingName, measure));
            }

            results.add(recipe);
        }

        return results;
    }
}


