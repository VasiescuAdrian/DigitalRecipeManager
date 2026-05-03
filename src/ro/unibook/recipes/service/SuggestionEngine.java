package ro.unibook.recipes.service;

import ro.unibook.recipes.model.Ingredient;
import ro.unibook.recipes.model.Recipe;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Motorul de sugestii care recomanda retete pe baza ingredientelor disponibile.
 *
 * Calculeaza un scor de potrivire:
 *      numar_ingrediente_potrivite / numar_total_ingrediente_reteta
 *
 * Rezultatul este o lista ordonata descrescator dupa scor.
 */





public class SuggestionEngine {

    public static class ScoredRecipe {
        private final Recipe recipe;
        private final double score;

        public ScoredRecipe(Recipe recipe, double score) {
            this.recipe = recipe;
            this.score = score;
        }

        public Recipe getRecipe() {
            return recipe;
        }

        public double getScore() {
            return score;
        }

        @Override
        public String toString() {
            return recipe.getName() + " (scor: " + String.format("%.2f", score) + ")";
        }
    }

    public List<ScoredRecipe> suggestRecipes(List<Recipe> allRecipes,
                                             List<Ingredient> availableIngredients) {

        Set<String> availableNames = availableIngredients.stream()
                .map(i -> i.getName().toLowerCase())
                .collect(Collectors.toSet());

        List<ScoredRecipe> scored = new ArrayList<>();

        for (Recipe r : allRecipes) {
            if (r.getIngredients().isEmpty()) continue;
            long matches = r.getIngredients().stream()
                    .map(i -> i.getName().toLowerCase())
                    .filter(availableNames::contains)
                    .count();

            double score = (double) matches / r.getIngredients().size();
            if (matches > 0) {
                scored.add(new ScoredRecipe(r, score));
            }
        }

        scored.sort(Comparator.comparingDouble(ScoredRecipe::getScore).reversed());
        return scored;
    }
}
