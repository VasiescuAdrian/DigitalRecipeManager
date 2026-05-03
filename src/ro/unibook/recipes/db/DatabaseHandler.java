package ro.unibook.recipes.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import ro.unibook.recipes.model.Ingredient;
import ro.unibook.recipes.model.Recipe;




/**
 * Clasa responsabila pentru gestionarea bazei de date SQLite.
 * Creeaza tabelele si ofera metode CRUD pentru retete si ingrediente.
 *
 * Tabele folosite:
 *  - recipes
 *  - ingredients
 *  - recipe_ingredients
 *
 * Este componenta centrala pentru persistenta datelor.
 */




public class DatabaseHandler {

    private static final String DB_URL = "jdbc:sqlite:recipes.db";

    public DatabaseHandler() {
        createTablesIfNeeded();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void createTablesIfNeeded() {
        String createRecipes = """
                CREATE TABLE IF NOT EXISTS recipes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    category TEXT,
                    instructions TEXT,
                    image_url TEXT
                );
                """;

        String createIngredients = """
                CREATE TABLE IF NOT EXISTS ingredients (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE
                );
                """;

        String createRecipeIngredients = """
                CREATE TABLE IF NOT EXISTS recipe_ingredients (
                    recipe_id INTEGER NOT NULL,
                    ingredient_id INTEGER NOT NULL,
                    quantity TEXT,
                    PRIMARY KEY (recipe_id, ingredient_id),
                    FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE,
                    FOREIGN KEY (ingredient_id) REFERENCES ingredients(id)
                );
                """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createRecipes);
            stmt.execute(createIngredients);
            stmt.execute(createRecipeIngredients);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ---------- CRUD RECIPE + INGREDIENTS ---------- //

    public int insertRecipe(Recipe recipe) {
        String sql = "INSERT INTO recipes(name, category, instructions, image_url) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, recipe.getName());
            ps.setString(2, recipe.getCategory());
            ps.setString(3, recipe.getInstructions());
            ps.setString(4, recipe.getImageUrl());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int recipeId = rs.getInt(1);
                recipe.setId(recipeId);
               
                for (Ingredient ing : recipe.getIngredients()) {
                    int ingId = getOrCreateIngredientId(conn, ing.getName());
                    linkRecipeIngredient(conn, recipeId, ingId, ing.getQuantity());
                }
                return recipeId;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private int getOrCreateIngredientId(Connection conn, String name) throws SQLException {
        String select = "SELECT id FROM ingredients WHERE name = ?";
        try (PreparedStatement ps = conn.prepareStatement(select)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        }
        String insert = "INSERT INTO ingredients(name) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        throw new SQLException("Nu am putut crea ingredientul: " + name);
    }

    private void linkRecipeIngredient(Connection conn, int recipeId, int ingredientId, String quantity) throws SQLException {
        String sql = "INSERT OR REPLACE INTO recipe_ingredients(recipe_id, ingredient_id, quantity) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            ps.setInt(2, ingredientId);
            ps.setString(3, quantity);
            ps.executeUpdate();
        }
    }

    public List<Recipe> getAllRecipes() {
        String sql = "SELECT * FROM recipes";
        List<Recipe> list = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Recipe r = mapRecipeBasic(rs);
                loadIngredientsForRecipe(conn, r);
                list.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Recipe> searchByName(String name) {
        String sql = "SELECT * FROM recipes WHERE lower(name) LIKE ?";
        List<Recipe> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + name.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Recipe r = mapRecipeBasic(rs);
                loadIngredientsForRecipe(conn, r);
                list.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Recipe> searchByCategory(String category) {
        String sql = "SELECT * FROM recipes WHERE lower(category) = ?";
        List<Recipe> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, category.toLowerCase());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Recipe r = mapRecipeBasic(rs);
                loadIngredientsForRecipe(conn, r);
                list.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void deleteRecipe(int id) {
        String sql = "DELETE FROM recipes WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // helpers

    private Recipe mapRecipeBasic(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        String category = rs.getString("category");
        String instructions = rs.getString("instructions");
        String imageUrl = rs.getString("image_url");
        return new Recipe(id, name, category, instructions, imageUrl);
    }

    private void loadIngredientsForRecipe(Connection conn, Recipe recipe) throws SQLException {
        String sql = """
                SELECT i.id, i.name, ri.quantity
                FROM ingredients i
                JOIN recipe_ingredients ri ON i.id = ri.ingredient_id
                WHERE ri.recipe_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipe.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Ingredient ing = new Ingredient(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("quantity")
                );
                recipe.addIngredient(ing);
            }
        }
    }
}
