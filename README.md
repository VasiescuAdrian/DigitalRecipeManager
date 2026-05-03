# Digital Recipe Manager (JavaFX + SQLite)

A desktop application built in Java for managing, discovering, and organizing cooking recipes.
The project combines local data persistence with external API integration and intelligent recipe suggestions.

---

## Features

* Add personal recipes manually
* Search recipes locally (by name, category, ingredients)
* Fetch recipes from **TheMealDB API**
* Save favorite recipes locally (SQLite database)
* Generate shopping lists automatically
* Suggest recipes based on available ingredients
* Visual statistics (recipes per category)

---

## Architecture

The application follows a **3-layer design**:

### UI Layer (JavaFX)

* User-friendly interface
* Recipe visualization and interaction
* Charts and statistics

### Logic Layer

* `RecipeManager`
* `RecipeAPIService`
* `SuggestionEngine`
* `ShoppingListGenerator`

Handles:

* Data processing
* Filtering
* API integration logic

### Data Layer

* `DatabaseHandler` (SQLite)

Supports:

* Persistent storage
* Export to `.json` / `.csv`

---

## Technologies Used

* Java 17+
* JavaFX
* SQLite (JDBC)
* Gson (JSON parsing)
* TheMealDB API → https://www.themealdb.com/api.php

---

## How to Run

### Requirements

* Java 17 or higher
* JavaFX SDK installed
* SQLite JDBC driver
* Gson library

### Steps

1. Clone the repository:

   ```bash
   git clone https://github.com/YOUR_USERNAME/RecipeApp.git
   ```

2. Open the project in your IDE (Eclipse / IntelliJ)

3. Add required libraries:

   * JavaFX SDK (set VM options if needed)
   * `sqlite-jdbc.jar`
   * `gson.jar`

4. Run the application:

   ```bash
   MainFX.java
   ```

---

## Project Goals

* Build a full desktop application in Java
* Integrate external APIs
* Work with relational databases (SQLite)
* Apply OOP principles and layered architecture
* Develop real-world problem-solving skills

---

## Highlights

* Intelligent recipe suggestion system based on available ingredients
* Hybrid system: API + local database
* Clean separation between UI, logic, and data layers

---

## Note

This project was developed as part of a learning journey in Java development, focusing on real-world application design and system architecture.

---

## Author

**Adrian-Damian Vasiescu**
