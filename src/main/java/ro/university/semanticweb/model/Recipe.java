package ro.university.semanticweb.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class Recipe {

    private String id;

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must have at most 100 characters")
    private String title;

    @NotBlank(message = "First cuisine is required")
    private String cuisineOne;

    @NotBlank(message = "Second cuisine is required")
    private String cuisineTwo;

    @NotBlank(message = "Difficulty is required")
    @Pattern(regexp = "Beginner|Intermediate|Advanced", message = "Choose a valid difficulty")
    private String difficulty;

    public Recipe() {
    }

    public Recipe(String id, String title, String cuisineOne, String cuisineTwo, String difficulty) {
        this.id = id;
        this.title = title;
        this.cuisineOne = cuisineOne;
        this.cuisineTwo = cuisineTwo;
        this.difficulty = difficulty;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCuisineOne() {
        return cuisineOne;
    }

    public void setCuisineOne(String cuisineOne) {
        this.cuisineOne = cuisineOne;
    }

    public String getCuisineTwo() {
        return cuisineTwo;
    }

    public void setCuisineTwo(String cuisineTwo) {
        this.cuisineTwo = cuisineTwo;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
}
