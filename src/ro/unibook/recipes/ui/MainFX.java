package ro.unibook.recipes.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import ro.unibook.recipes.db.DatabaseHandler;
import ro.unibook.recipes.model.Ingredient;
import ro.unibook.recipes.model.Recipe;
import ro.unibook.recipes.service.*;

import java.util.*;

public class MainFX extends Application {

    private RecipeManager recipeManager;
    private RecipeAPIService apiService;
    private SuggestionEngine suggestionEngine;
    private ShoppingListGenerator shoppingListGenerator;
    private AISuggestionService aiService;

    private BorderPane root;

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) {

        recipeManager = new RecipeManager(new DatabaseHandler());
        apiService = new RecipeAPIService();
        suggestionEngine = new SuggestionEngine();
        shoppingListGenerator = new ShoppingListGenerator();
        aiService = new AISuggestionService();

        root = new BorderPane();
        root.setPadding(new Insets(10));

        //  MENIU 
        VBox menu = new VBox(12);
        menu.setPadding(new Insets(15));
        menu.setPrefWidth(220);
        menu.setStyle("-fx-background-color: #2c3e50;");

        Button btnAdd = styledButton("Adauga reteta");
        Button btnLocal = styledButton("Retete locale");
        Button btnOnline = styledButton("Cauta online");
        Button btnShopping = styledButton("Lista de cumparaturi");
        Button btnSuggest = styledButton("Sugestii ingrediente");
        Button btnDelete = styledButton("Sterge reteta");
        Button btnExport = styledButton("Export fisier");
        Button btnAI = styledButton("Sugestii AI");

        menu.getChildren().addAll(
                btnAdd, btnLocal, btnOnline, btnShopping,
                btnSuggest, btnDelete, btnExport, btnAI
        );

        root.setLeft(menu);

        btnAdd.setOnAction(e -> root.setCenter(addRecipePane()));
        btnLocal.setOnAction(e -> root.setCenter(localRecipesPane()));
        btnOnline.setOnAction(e -> root.setCenter(onlineSearchPane()));
        btnShopping.setOnAction(e -> root.setCenter(shoppingListPane()));
        btnSuggest.setOnAction(e -> root.setCenter(suggestionPane()));
        btnDelete.setOnAction(e -> root.setCenter(deleteRecipePane()));
        btnExport.setOnAction(e -> {
            recipeManager.exportToFile("retete.txt");
            showAlert("Export realizat!");
        });
        btnAI.setOnAction(e -> root.setCenter(aiSuggestionPane()));

        Scene scene = new Scene(root, 1000, 600);
        stage.setTitle("Carte Digitala de Retete");
        stage.setScene(scene);
        stage.show();
    }

    // BUTON 
    private Button styledButton(String text) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle("""
            -fx-background-color: #34495e;
            -fx-text-fill: white;
            -fx-font-weight: bold;
        """);
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #1abc9c; -fx-text-fill: white;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color: #34495e; -fx-text-fill: white;"));
        return b;
    }

    //  ADAUGARE 
    private Pane addRecipePane() {
        GridPane p = new GridPane();
        p.setPadding(new Insets(15));
        p.setVgap(10); p.setHgap(10);

        TextField tfName = new TextField();
        TextField tfCat = new TextField();
        TextArea taInstr = new TextArea();
        TextArea taIng = new TextArea();
        taIng.setPromptText("oua 2\nfaina 200g");

        Button save = styledButton("Salveaza");

        p.addRow(0, new Label("Nume:"), tfName);
        p.addRow(1, new Label("Categorie:"), tfCat);
        p.addRow(2, new Label("Instructiuni:"), taInstr);
        p.addRow(3, new Label("Ingrediente:"), taIng);
        p.add(save, 1, 4);

        save.setOnAction(e -> {
            Recipe r = new Recipe(tfName.getText(), tfCat.getText(), taInstr.getText());
            for (String line : taIng.getText().split("\n")) {
                if (!line.isBlank()) {
                    String[] pz = line.split(" ", 2);
                    r.addIngredient(new Ingredient(pz[0], pz.length > 1 ? pz[1] : ""));
                }
            }
            recipeManager.addRecipe(r);
            showAlert("Reteta salvata!");
            tfName.clear(); tfCat.clear(); taInstr.clear(); taIng.clear();
        });

        return p;
    }

    // LISTARE 
    private Pane localRecipesPane() {
        ListView<String> list = new ListView<>();
        for (Recipe r : recipeManager.getAllRecipes()) {
            StringBuilder sb = new StringBuilder(r + "\n");
            for (Ingredient i : r.getIngredients())
                sb.append("  - ").append(i).append("\n");
            list.getItems().add(sb.toString());
        }
        return new VBox(10, new Label("Retete locale:"), list);
    }

    // CAUTARE ONLINE 
    private Pane onlineSearchPane() {
        VBox pane = new VBox(10);
        pane.setPadding(new Insets(15));
        pane.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-border-radius: 5;");

        TextField tfQuery = new TextField();
        tfQuery.setPromptText("Cauta dupa nume...");

        ListView<Recipe> listView = new ListView<>();
        listView.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px;");

        Button btnSearch = styledButton("Cauta");
        Button btnSave = styledButton("Salveaza reteta selectata");

        // CAUTARE
        btnSearch.setOnAction(e -> {
            listView.getItems().clear();
            try {
                List<Recipe> results = apiService.searchOnline(tfQuery.getText().trim());

                if (results.isEmpty()) {
                    showAlert("Nu s-au gasit retete online");
                    return;
                }

                listView.getItems().addAll(results);

            } catch (Exception ex) {
                showAlert("Eroare API: " + ex.getMessage());
            }
        });

        // SALVARE SELECTATA
        btnSave.setOnAction(e -> {
            Recipe selected = listView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Selecteaza o reteta din lista");
                return;
            }

            recipeManager.addRecipe(selected);
            showAlert("Reteta \"" + selected.getName() + "\" a fost salvata");
        });

        pane.getChildren().addAll(
                new Label("Cauta retete online:"),
                tfQuery,
                btnSearch,
                listView,
                btnSave
        );

        return pane;
    }

   

    //  SHOPPING LIST 
    private Pane shoppingListPane() {
        VBox p = new VBox(10);
        p.setPadding(new Insets(15));

        ComboBox<Recipe> cb = new ComboBox<>();
        cb.getItems().addAll(recipeManager.getAllRecipes());

        ListView<Recipe> selected = new ListView<>();
        Button add = styledButton("Adauga reteta");
        Button gen = styledButton("Genereaza lista");

        ListView<String> result = new ListView<>();

        add.setOnAction(e -> {
            Recipe r = cb.getValue();
            if (r != null && !selected.getItems().contains(r))
                selected.getItems().add(r);
        });

        gen.setOnAction(e -> {
            List<Recipe> recipes = new ArrayList<>(selected.getItems());
            Map<String, String> map = shoppingListGenerator.generate(recipes);
            result.getItems().clear();
            map.forEach((k, v) -> result.getItems().add(k + ": " + v));
        });

        p.getChildren().addAll(
                new Label("Selecteaza retete:"),
                cb, add,
                new Label("Retete alese:"), selected,
                gen,
                new Label("Lista de cumparaturi:"), result
        );

        return p;
    }

    //  SUGESTII 
    private Pane suggestionPane() {
        VBox p = new VBox(10);
        TextArea ta = new TextArea();
        ListView<String> list = new ListView<>();
        Button b = styledButton("Sugereaza");

        b.setOnAction(e -> {
            List<Ingredient> ing = new ArrayList<>();
            for (String s : ta.getText().split("\n"))
                if (!s.isBlank()) ing.add(new Ingredient(s, ""));
            suggestionEngine.suggestRecipes(recipeManager.getAllRecipes(), ing)
                    .forEach(sr -> list.getItems().add(sr.toString()));
        });

        p.getChildren().addAll(ta, b, list);
        return p;
    }

    //  DELETE 
    private Pane deleteRecipePane() {
        VBox p = new VBox(10);
        ComboBox<Recipe> cb = new ComboBox<>();
        cb.getItems().addAll(recipeManager.getAllRecipes());
        Button del = styledButton("Sterge");

        del.setOnAction(e -> {
            Recipe r = cb.getValue();
            if (r != null) {
                recipeManager.removeRecipe(r.getId());
                cb.getItems().remove(r);
                showAlert("Stearsa");
            }
        });

        p.getChildren().addAll(cb, del);
        return p;
    }

    //  AI 
    private Pane aiSuggestionPane() {
        VBox p = new VBox(10);
        TextArea in = new TextArea();
        TextArea out = new TextArea();
        out.setEditable(false);
        Button b = styledButton("Genereaza");

        b.setOnAction(e -> {
            List<Ingredient> ing = new ArrayList<>();
            for (String s : in.getText().split("\n"))
                if (!s.isBlank()) ing.add(new Ingredient(s, ""));
            out.setText(aiService.generateSuggestions(ing));
        });

        p.getChildren().addAll(in, b, out);
        return p;
    }

    private void showAlert(String m) {
        new Alert(Alert.AlertType.INFORMATION, m).showAndWait();
    }
}

