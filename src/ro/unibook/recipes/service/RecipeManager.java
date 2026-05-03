package ro.unibook.recipes.service;

import ro.unibook.recipes.db.DatabaseHandler;
import ro.unibook.recipes.model.Recipe;

import java.util.List;


import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import ro.unibook.recipes.model.Ingredient;





/**
 * Clasa care asigura logica principala a aplicatiei
 * si comunicarea dintre UI, baza de date si modulul de retete.
 *
 * Functionalitati:
 * - adaugare reteta,
 * - stergere reteta,
 * - cautare dupa nume sau categorie,
 * - listarea tuturor retetelor.
 */






public class RecipeManager {

    private final DatabaseHandler db;

    public RecipeManager(DatabaseHandler db) {
        this.db = db;
    }

    public void addRecipe(Recipe recipe) {
        db.insertRecipe(recipe);
    }

    public void removeRecipe(int id) {
        db.deleteRecipe(id);
    }

    public List<Recipe> getAllRecipes() {
        return db.getAllRecipes();
    }

    public List<Recipe> searchByName(String name) {
        return db.searchByName(name);
    }

    public List<Recipe> searchByCategory(String category) {
        return db.searchByCategory(category);                 
        }
    
    
    
    public void exportToFile(String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {

            for (Recipe r : getAllRecipes()) {
                pw.println("ID: " + r.getId());
                pw.println("Nume: " + r.getName());
                pw.println("Categorie: " + r.getCategory());
                pw.println("Ingrediente:");

                for (Ingredient ing : r.getIngredients()) {
                    pw.println("  - " + ing.getName() + ": " + ing.getQuantity());
                }

                pw.println("Instructiuni:");
                pw.println(r.getInstructions());
                pw.println("------------------------------------");
            }

            System.out.println("Export realizat in fisierul: " + filename);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
