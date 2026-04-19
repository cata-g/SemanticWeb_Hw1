package ro.university.semanticweb.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.university.semanticweb.model.AppUser;
import ro.university.semanticweb.model.Recipe;
import ro.university.semanticweb.service.XmlRecipeService;

import java.util.List;

@Controller
public class RecipeController {

    private static final List<String> DIFFICULTIES = List.of("Beginner", "Intermediate", "Advanced");

    private final XmlRecipeService xmlService;

    public RecipeController(XmlRecipeService xmlService) {
        this.xmlService = xmlService;
    }

    @ModelAttribute("recipe")
    public Recipe recipeForm() {
        return new Recipe();
    }

    @ModelAttribute("appUser")
    public AppUser userForm() {
        return new AppUser();
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String userId,
                       @RequestParam(required = false) String cuisine,
                       Model model) throws Exception {
        preparePageModel(model, userId, cuisine);
        return "index";
    }

    @PostMapping("/recipes")
    public String addRecipe(@Valid @ModelAttribute("recipe") Recipe recipe,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes) throws Exception {
        if (recipe.getCuisineOne() != null && recipe.getCuisineOne().equals(recipe.getCuisineTwo())) {
            bindingResult.rejectValue("cuisineTwo", "duplicate", "Choose two different cuisine types");
        }
        if (bindingResult.hasErrors()) {
            preparePageModel(model, null, null);
            model.addAttribute("appUser", new AppUser());
            return "index";
        }
        xmlService.addRecipe(recipe);
        redirectAttributes.addFlashAttribute("message", "Recipe saved to XML.");
        return "redirect:/";
    }

    @PostMapping("/users")
    public String addUser(@Valid @ModelAttribute("appUser") AppUser user,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) throws Exception {
        if (bindingResult.hasErrors()) {
            preparePageModel(model, null, null);
            model.addAttribute("recipe", new Recipe());
            return "index";
        }
        xmlService.addUser(user);
        redirectAttributes.addFlashAttribute("message", "User saved to XML.");
        return "redirect:/";
    }

    @GetMapping("/recommendations/skill")
    public String skillRecommendations(@RequestParam(required = false) String userId, Model model) throws Exception {
        AppUser user = userId == null || userId.isBlank() ? xmlService.firstUser() : xmlService.findUserById(userId);
        model.addAttribute("title", "Recipes matching cooking skill");
        model.addAttribute("user", user);
        model.addAttribute("recipes", xmlService.recommendByUserSkill(userId));
        return "results";
    }

    @GetMapping("/recommendations/skill-and-cuisine")
    public String skillAndCuisineRecommendations(@RequestParam(required = false) String userId, Model model) throws Exception {
        AppUser user = userId == null || userId.isBlank() ? xmlService.firstUser() : xmlService.findUserById(userId);
        model.addAttribute("title", "Recipes matching skill and cuisine");
        model.addAttribute("user", user);
        model.addAttribute("recipes", xmlService.recommendByUserSkillAndCuisine(userId));
        return "results";
    }

    @GetMapping("/recipes/{id}")
    public String recipeDetails(@PathVariable String id, Model model) throws Exception {
        Recipe recipe = xmlService.findRecipeById(id);
        if (recipe == null) {
            return "redirect:/";
        }
        model.addAttribute("recipe", recipe);
        return "details";
    }

    @GetMapping("/recipes/by-cuisine")
    public String recipesByCuisine(@RequestParam String cuisine, Model model) throws Exception {
        preparePageModel(model, null, cuisine);
        return "index";
    }

    private void preparePageModel(Model model, String userId, String cuisine) throws Exception {
        model.addAttribute("recipes", xmlService.findAllRecipes());
        model.addAttribute("users", xmlService.findAllUsers());
        model.addAttribute("selectedUserId", userId);
        model.addAttribute("selectedCuisine", cuisine);
        model.addAttribute("firstUser", xmlService.firstUser());
        model.addAttribute("recipeTable", xmlService.transformRecipesToHtml(userId, cuisine));
        addOptions(model);
    }

    private void addOptions(Model model) throws Exception {
        model.addAttribute("difficulties", DIFFICULTIES);
        model.addAttribute("cuisines", xmlService.cuisineOptions());
    }
}
