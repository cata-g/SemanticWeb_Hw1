package ro.university.semanticweb.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AppUser {

    private String id;

    @NotBlank(message = "Name is required")
    @Size(max = 50, message = "Name must have at most 50 characters")
    private String name;

    @NotBlank(message = "Surname is required")
    @Size(max = 50, message = "Surname must have at most 50 characters")
    private String surname;

    @NotBlank(message = "Cooking skill is required")
    @Pattern(regexp = "Beginner|Intermediate|Advanced", message = "Choose a valid cooking skill")
    private String cookingSkill;

    @NotBlank(message = "Preferred cuisine is required")
    private String preferredCuisine;

    public AppUser() {
    }

    public AppUser(String id, String name, String surname, String cookingSkill, String preferredCuisine) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.cookingSkill = cookingSkill;
        this.preferredCuisine = preferredCuisine;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getCookingSkill() {
        return cookingSkill;
    }

    public void setCookingSkill(String cookingSkill) {
        this.cookingSkill = cookingSkill;
    }

    public String getPreferredCuisine() {
        return preferredCuisine;
    }

    public void setPreferredCuisine(String preferredCuisine) {
        this.preferredCuisine = preferredCuisine;
    }
}
