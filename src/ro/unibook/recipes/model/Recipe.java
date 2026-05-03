package ro.unibook.recipes.model;

import java.util.ArrayList;
import java.util.List;


/**
 * Reprezinta o reteta culinara.
 * Contine:
 * - id generat automat,
 * - nume,
 * - categorie,
 * - instructiuni de preparare,
 * - lista de ingrediente.
 *
 * Obiectele Recipe sunt folosite pentru retete introduse manual
 * si pentru cele preluate din API-ul TheMealDB.
 */





public class Recipe {
    private int id;
    private String name;
    private String category;
    private String instructions;
    private String imageUrl; 
    private final List<Ingredient> ingredients = new ArrayList<>();

    public Recipe() {}

    public Recipe(String name, String category, String instructions) {
        this.name = name;
        this.category = category;
        this.instructions = instructions;
    }

    public Recipe(int id, String name, String category, String instructions, String imageUrl) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.instructions = instructions;
        this.imageUrl = imageUrl;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) { this.id = id; }

    public String getName() {
        return name;
    }

    public void setName(String name) { this.name = name; }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) { this.category = category; }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) { this.instructions = instructions; }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public void addIngredient(Ingredient ingredient) {
        ingredients.add(ingredient);
    }

    public void removeIngredient(Ingredient ingredient) {
        ingredients.remove(ingredient);
    }

    @Override
    public String toString() {
        return "[" + id + "] " + name + " (" + category + ")";
    }
}