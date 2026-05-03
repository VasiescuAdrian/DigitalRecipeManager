package ro.unibook.recipes.model;

import java.util.Objects;

/**
 * Model pentru un ingredient dintr-o reteta.
 * Contine:
 * - id,
 * - nume,
 * - cantitate (ex: "200g", "2 buc").
 *
 * Este folosit atat pentru ingrediente adaugate manual,
 * cat si pentru cele obtinute automat prin API.
 */








public class Ingredient {
    private int id;
    private String name;
    private String quantity; 

    public Ingredient() {}

    public Ingredient(String name, String quantity) {
        this.name = name;
        this.quantity = quantity;
    }

    public Ingredient(int id, String name, String quantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) { this.id = id; }

    public String getName() {
        return name;
    }

    public void setName(String name) { this.name = name; }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) { this.quantity = quantity; }

    @Override
    public String toString() {
        return name + " (" + quantity + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ingredient)) return false;
        Ingredient that = (Ingredient) o;
        return Objects.equals(name.toLowerCase(), that.name.toLowerCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase());
    }
}