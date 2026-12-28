package rs.ac.uns.ftn.dishcovery.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import rs.ac.uns.ftn.dishcovery.data.model.RecipeSummary;

public final class SampleRecipes {
    private static final List<String> PLANT_BASED = List.of("Vegan", "Vegetarian", "Fasting");
    public static final List<RecipeSummary> ALL = List.of(
        new RecipeSummary("Tomato sandwich", "Ana", "Sandwich", "Breakfast",
                PLANT_BASED, List.of("No cooking"), List.of("Gluten"),
                List.of("Bread", "Tomato", "Avocado"), 10, 2, 4.8),
        new RecipeSummary("Peanut banana sandwich", "Marko", "Sandwich", "Breakfast",
                PLANT_BASED, List.of("No cooking"), List.of("Gluten", "Peanuts"),
                List.of("Bread", "Banana", "Peanut butter"), 10, 2, 4.5),
        new RecipeSummary("Tomato pasta", "Ana", "Pasta", "Lunch",
                PLANT_BASED, List.of("Boiling"), List.of("Gluten"),
                List.of("Pasta", "Tomato"), 25, 2, 4.8),
        new RecipeSummary("Mushroom pasta", "Marko", "Pasta", "Dinner",
                List.of("Vegetarian"), List.of("Boiling", "Frying"), List.of("Gluten", "Milk"),
                List.of("Pasta", "Mushrooms", "Cream"), 35, 4, 4.6),
        new RecipeSummary("Tomato soup", "Mila", "Soup", "Lunch",
                PLANT_BASED, List.of("Boiling"), List.of("Celery"),
                List.of("Tomato", "Celery", "Onion"), 40, 4, 4.9),
        new RecipeSummary("Banana pancakes", "Ana", "Pancakes", "Breakfast",
                List.of("Vegetarian"), List.of("Frying"), List.of("Eggs", "Gluten", "Milk"),
                List.of("Banana", "Eggs", "Flour", "Milk"), 20, 2, 4.7),
        new RecipeSummary("Slow roasted vegetables", "Mila", "Vegetables", "Dinner",
                PLANT_BASED, List.of("Baking"), List.of(),
                List.of("Tomato", "Onion", "Potato"), 120, 4, 4.4)
    );

    public static List<String>getAllIngredients(){
        Set<String> ingredients=new TreeSet<>();

        for (RecipeSummary recipe:ALL){
            ingredients.addAll(recipe.ingredients);
        }

        return new ArrayList<>(ingredients);
    }
}
