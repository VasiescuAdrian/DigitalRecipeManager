package ro.unibook.recipes.service;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import ro.unibook.recipes.model.Ingredient;

public class AISuggestionService {

    private static final String API_URL = "---";
    private static final String API_KEY = "---";

    /**
     * Genereaza sugestii de retete folosind OpenAI API
     */
    public String generateSuggestions(List<Ingredient> ingredients) {
        try {
            String prompt = buildPrompt(ingredients);

            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", "gpt-3.5-turbo");

            JsonArray messages = new JsonArray();
            JsonObject message = new JsonObject();
            message.addProperty("role", "user");
            message.addProperty("content", prompt);
            messages.add(message);

            requestBody.add("messages", messages);
            requestBody.addProperty("temperature", 0.7);

            HttpURLConnection connection =
                    (HttpURLConnection) new URL(API_URL).openConnection();

            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization", "Bearer " + API_KEY);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            try (OutputStream os = connection.getOutputStream()) {
                os.write(requestBody.toString().getBytes(StandardCharsets.UTF_8));
            }

            String response = new String(connection.getInputStream().readAllBytes());
            return parseResponse(response);

        } catch (Exception e) {
            return """
            	    AI indisponibil (limita API / lipsa credit).
            	    
            	    Sugestii demo:
            	    1. Omleta cu legume
            	    2. Paste simple
            	    3. Clatite
            	    """;
            	}
    }

    /**
     * Construieste prompt-ul trimis catre AI
     */
    private String buildPrompt(List<Ingredient> ingredients) {
        StringBuilder sb = new StringBuilder();
        sb.append("Ingrediente disponibile:\n");

        for (Ingredient ing : ingredients) {
            sb.append("- ").append(ing.getName()).append("\n");
        }

        sb.append("\nSugereaza 3 retete simple care pot fi gatite cu aceste ingrediente.");
        return sb.toString();
    }

    /**
     * Extrage textul raspunsului AI
     */
    private String parseResponse(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        return root
                .getAsJsonArray("choices")
                .get(0)
                .getAsJsonObject()
                .getAsJsonObject("message")
                .get("content")
                .getAsString();
    }
   

    
}
