package test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import ro.unibook.recipes.db.DatabaseHandler;
import ro.unibook.recipes.model.Recipe;
import ro.unibook.recipes.service.RecipeManager;

public class DeleteRecipeTest {

    @Test
    public void testDeleteRecipe() {
        DatabaseHandler db = new DatabaseHandler();
        RecipeManager manager = new RecipeManager(db);

        
        Recipe recipe = new Recipe("DeleteTest", "Test", "Testing delete.");
        manager.addRecipe(recipe);

        
        int id = recipe.getId();
        assertTrue(id > 0, "ID-ul nu a fost setat corect dupa insert!");

        
        assertFalse(manager.searchByName("DeleteTest").isEmpty(),
                "Reteta nu exista inainte de stergere!");

        
        manager.removeRecipe(id);

        
        assertTrue(manager.searchByName("DeleteTest").isEmpty(),
                "Reteta inca exista dupa stergere!");
    }
}

