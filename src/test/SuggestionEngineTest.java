package test;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;

import ro.unibook.recipes.model.Ingredient;
import ro.unibook.recipes.model.Recipe;
import ro.unibook.recipes.service.SuggestionEngine;

public class SuggestionEngineTest {

    @Test
    public void testSuggestions() {
        SuggestionEngine engine = new SuggestionEngine();

        
        Recipe r1 = new Recipe("Omleta", "Breakfast", "Mix and fry.");
        r1.addIngredient(new Ingredient("Oua", "2"));
        r1.addIngredient(new Ingredient("Sare", "1g"));

       
        List<Ingredient> available = List.of(
            new Ingredient("Oua", "2")
        );

        var suggestions = engine.suggestRecipes(List.of(r1), available);

        assertFalse(suggestions.isEmpty());
        assertEquals("Omleta", suggestions.get(0).getRecipe().getName());
    }
}
