package ro.unibook.recipes;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import ro.unibook.recipes.db.DatabaseHandler;
import ro.unibook.recipes.model.Ingredient;
import ro.unibook.recipes.model.Recipe;
import ro.unibook.recipes.service.RecipeAPIService;
import ro.unibook.recipes.service.RecipeManager;
import ro.unibook.recipes.service.ShoppingListGenerator;
import ro.unibook.recipes.service.SuggestionEngine;
import ro.unibook.recipes.service.AISuggestionService;




public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        DatabaseHandler db = new DatabaseHandler();
        RecipeManager recipeManager = new RecipeManager(db);
        RecipeAPIService apiService = new RecipeAPIService();
        SuggestionEngine suggestionEngine = new SuggestionEngine();
        ShoppingListGenerator shoppingListGenerator = new ShoppingListGenerator();
        AISuggestionService aiSuggestionService = new AISuggestionService();


        boolean running = true;
        while (running) {
            printMenu();
            String option = scanner.nextLine();
            switch (option) {
            case "1" -> addManualRecipe(recipeManager);
            case "2" -> listLocalRecipes(recipeManager);
            case "3" -> searchOnlineRecipes(apiService, recipeManager);
            case "4" -> generateShoppingList(recipeManager, shoppingListGenerator);
            case "5" -> suggestByIngredients(recipeManager, suggestionEngine);
            case "6" -> deleteRecipe(recipeManager);   
            case "7" -> recipeManager.exportToFile("retete.txt");
            case "8" -> suggestByIngredientsAI(aiSuggestionService);


            case "0" -> running = false;
            default -> System.out.println("Optiune invalida.");
        }

        }

        System.out.println("La revedere!");
    }

    private static void printMenu() {
        System.out.println("\n	 Carte Digitala de Retete ");
        System.out.println("1. Adauga reteta manual");
        System.out.println("2. Afiseaza retetele locale");
        System.out.println("3. Cauta retete online (TheMealDB) si salveaza");
        System.out.println("4. Genereaza lista de cumparaturi");
        System.out.println("5. Sugestii de retete pe baza ingredientelor disponibile");
        System.out.println("6. Sterge o reteta");
        System.out.println("7. Exporta in fisier");
        System.out.println("8. Sugestii AI (OpenAI)");
        System.out.println("0. Iesire");
        System.out.print("Alege o optiune: ");
    }

    private static void addManualRecipe(RecipeManager recipeManager) {
        System.out.print("Nume reteta: ");
        String name = scanner.nextLine();
        System.out.print("Categorie: ");
        String category = scanner.nextLine();
        System.out.println("Instrucțiuni (linie goala pentru final): ");
        StringBuilder instr = new StringBuilder();
        while (true) {
            String line = scanner.nextLine();
            if (line.isBlank()) break;
            instr.append(line).append("\n");
        }

        Recipe r = new Recipe(name, category, instr.toString());

        System.out.println("Introdu ingredientele (linie goala pentru final):");
        while (true) {
            System.out.print("Nume ingredient (gol pentru stop): ");
            String ingName = scanner.nextLine();
            if (ingName.isBlank()) break;
            System.out.print("Cantitate: ");
            String qty = scanner.nextLine();
            r.addIngredient(new Ingredient(ingName, qty));
        }

        recipeManager.addRecipe(r);
        System.out.println("Reteta salvata cu ID: " + r.getId());
    }

    private static void suggestByIngredientsAI(AISuggestionService aiService) {
        System.out.println("Introdu ingredientele disponibile pentru AI (linie goala pentru final):");

        List<Ingredient> available = new ArrayList<>();
        while (true) {
            System.out.print("Ingredient (gol = stop): ");
            String name = scanner.nextLine();
            if (name.isBlank()) break;
            available.add(new Ingredient(name, ""));
        }

        if (available.isEmpty()) {
            System.out.println("Nu ai introdus ingrediente.");
            return;
        }

        String response = aiService.generateSuggestions(available);

        System.out.println("\nSugestii generate de AI:");
        System.out.println("--------------------------------");
        System.out.println(response);
        System.out.println("--------------------------------");
    }

    
    
    
    
    private static void listLocalRecipes(RecipeManager recipeManager) {
        List<Recipe> recipes = recipeManager.getAllRecipes();
        if (recipes.isEmpty()) {
            System.out.println("Nu exista retete in baza de date.");
            return;
        }
        for (Recipe r : recipes) {
            System.out.println(r);
            for (Ingredient ing : r.getIngredients()) {
                System.out.println("   - " + ing);
            }
        }
    }
    
    private static void deleteRecipe(RecipeManager recipeManager) {
        List<Recipe> recipes = recipeManager.getAllRecipes();

        if (recipes.isEmpty()) {
            System.out.println("Nu exista retete de sters.");
            return;
        }

        System.out.println("\nRetete existente:");
        for (Recipe r : recipes) {
            System.out.println("ID: " + r.getId() + " | " + r.getName());
        }

        System.out.print("\nIntrodu ID-ul retetei de sters (0 pentru anulare): ");
        String input = scanner.nextLine().trim();

        if (input.isEmpty()) {
            System.out.println("Operatie anulata.");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("ID invalid.");
            return;
        }

        if (id == 0) {
            System.out.println("Stergere anulata.");
            return;
        }

        recipeManager.removeRecipe(id);
        System.out.println("Reteta a fost stearsa.");
    }

    
    
    
    
    
    
    
    
    
    

    private static void searchOnlineRecipes(RecipeAPIService apiService,
	            RecipeManager recipeManager) {
	System.out.print("Cauta online dupa nume: ");
	String query = scanner.nextLine();
	
	try {
		List<Recipe> results = apiService.searchOnline(query);
		if (results.isEmpty()) {
		System.out.println("Nu s-au gasit retete online.");
		return;
	}
	
	int index = 1;
	for (Recipe r : results) {
	System.out.println(index++ + ". " + r.getName()
	+ " (" + r.getCategory() + ")");
	}
	
	System.out.print("Alege numarul retetei de salvat (0 pentru niciuna): ");
	String input = scanner.nextLine().trim();
	
	if (input.isEmpty()) {
	System.out.println("Nu ai selectat nicio reteta.");
	return;
	}
	
	int choice;
	try {
	choice = Integer.parseInt(input);
	} catch (NumberFormatException e) {
	System.out.println("Input invalid. Introdu un numar.");
	return;
	}
	
	if (choice == 0) {
		System.out.println("Nicio reteta nu a fost salvata.");
		return;
	}
	
	if (choice < 1 || choice > results.size()) {
		System.out.println("Numar invalid.");
		return;
	}
	
	Recipe selected = results.get(choice - 1);
	recipeManager.addRecipe(selected);
	System.out.println("Reteta \"" + selected.getName() + "\" a fost salvata local.");
	
	} catch (IOException e) {
		System.out.println("Eroare la apelul API: " + e.getMessage());
	}
	}


    private static void generateShoppingList(RecipeManager recipeManager,
                                             ShoppingListGenerator generator) {
        List<Recipe> recipes = recipeManager.getAllRecipes();
        if (recipes.isEmpty()) {
            System.out.println("Nu exista retete locale.");
            return;
        }
        System.out.println("Folosesc TOATE retetele locale pentru lista de cumparaturi.");
        var list = generator.generate(recipes);
        System.out.println("\nLista de cumparaturi:");
        list.forEach((name, qty) ->
                System.out.println("- " + name + ": " + qty));
    }

    private static void suggestByIngredients(RecipeManager recipeManager,
                                             SuggestionEngine engine) {
        System.out.println("Introdu ingredientele disponibile (linie goala pentru final):");
        List<Ingredient> available = new ArrayList<>();
        while (true) {
            System.out.print("Ingredient (gol = stop): ");
            String name = scanner.nextLine();
            if (name.isBlank()) break;
            available.add(new Ingredient(name, ""));
        }

        List<Recipe> allRecipes = recipeManager.getAllRecipes();
        List<SuggestionEngine.ScoredRecipe> suggestions =
                engine.suggestRecipes(allRecipes, available);

        if (suggestions.isEmpty()) {
            System.out.println("Nu s-au gasit retete potrivite.");
        } else {
            System.out.println("Sugestii (ordonate dupa scor):");
            for (SuggestionEngine.ScoredRecipe sr : suggestions) {
                System.out.println(sr);
            }
        }
    }
}
