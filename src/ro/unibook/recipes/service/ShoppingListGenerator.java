package ro.unibook.recipes.service;

import ro.unibook.recipes.model.Ingredient;
import ro.unibook.recipes.model.Recipe;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Genereaza lista de cumparaturi pe baza retetelor selectate.
 *
 * Daca mai multe retete folosesc acelasi ingredient,
 * cantitatile sunt combinate in formatul:
 *      "200g + 100g".
 */


public class ShoppingListGenerator {

    public Map<String, String> generate(List<Recipe> recipes) {
        Map<String, String> result = new LinkedHashMap<>();

        for (Recipe r : recipes) {
            for (Ingredient ing : r.getIngredients()) {
                String key = ing.getName();
                String q = ing.getQuantity();
            
                if (result.containsKey(key)) {
                    String existing = result.get(key);
                    result.put(key, existing + " + " + q);
                } else {
                    result.put(key, q);
                }
            }
        }
        return result;
    }
}
