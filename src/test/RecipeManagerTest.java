package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import ro.unibook.recipes.db.DatabaseHandler;
import ro.unibook.recipes.model.Recipe;
import ro.unibook.recipes.service.RecipeManager;

public class RecipeManagerTest {

    @Test
    public void testAddRecipe() {
        DatabaseHandler db = new DatabaseHandler();
        RecipeManager manager = new RecipeManager(db);

        Recipe r = new Recipe("TestRecipe", "TestCategory", "Mix ingredients.");
        int oldSize = manager.getAllRecipes().size();

        manager.addRecipe(r);

        int newSize = manager.getAllRecipes().size();

        assertEquals(oldSize + 1, newSize);
    }
}
