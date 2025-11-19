package org.example.maleplanner.controller;

import jakarta.validation.Valid;
import org.example.maleplanner.dto.MealPlanDto;
import org.example.maleplanner.dto.RecipeDto;
import org.example.maleplanner.dto.ShoppingListItemDto;
import org.example.maleplanner.entity.Recipe;
import org.example.maleplanner.entity.User;
import org.example.maleplanner.service.MealPlanService;
import org.example.maleplanner.service.RecipeService;
import org.example.maleplanner.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/recipes")
@PreAuthorize("isAuthenticated()")
public class RecipeController {

	private final RecipeService recipeService;
	private final UserService userService;
	private final MealPlanService mealPlanService;

	public RecipeController(RecipeService recipeService, UserService userService, MealPlanService mealPlanService) {
		this.recipeService = recipeService;
		this.userService = userService;
		this.mealPlanService = mealPlanService;
	}

	@GetMapping
	public String list(Authentication authentication, Model model) {
		User user = getCurrentUser(authentication);
		model.addAttribute("recipes", recipeService.findAllForUser(user));
		return "recipes/list";
	}

	@GetMapping("/new")
	public String createForm(Model model) {
		RecipeDto dto = recipeService.prepareNewRecipeDto();
		model.addAttribute("recipe", dto);
		model.addAttribute("isCreate", true);
		return "recipes/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("recipe") RecipeDto recipeDto,
	                     BindingResult bindingResult,
	                     Authentication authentication,
	                     Model model) {
		if (bindingResult.hasErrors()) {
			recipeDto.ensureIngredients(Math.max(recipeDto.getIngredients().size(), 3));
			model.addAttribute("isCreate", true);
			return "recipes/form";
		}
		User user = getCurrentUser(authentication);
		recipeService.create(user, recipeDto);
		return "redirect:/recipes";
	}

	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable Long id, Authentication authentication, Model model) {
		User user = getCurrentUser(authentication);
		Recipe recipe = recipeService.findByIdForUser(id, user)
			.orElseThrow(() -> new IllegalArgumentException("Рецепт не знайдено"));
		RecipeDto dto = recipeService.mapToDto(recipe);
		model.addAttribute("recipe", dto);
		model.addAttribute("isCreate", false);
		return "recipes/form";
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id,
	                     @Valid @ModelAttribute("recipe") RecipeDto recipeDto,
	                     BindingResult bindingResult,
	                     Authentication authentication,
	                     Model model) {
		if (bindingResult.hasErrors()) {
			recipeDto.ensureIngredients(Math.max(recipeDto.getIngredients().size(), 1));
			model.addAttribute("isCreate", false);
			return "recipes/form";
		}
		User user = getCurrentUser(authentication);
		recipeService.update(user, id, recipeDto);
		return "redirect:/recipes/" + id;
	}

	@GetMapping("/{id}")
	public String view(@PathVariable Long id, Authentication authentication, Model model) {
		User user = getCurrentUser(authentication);
		Recipe recipe = recipeService.findByIdForUser(id, user)
			.orElseThrow(() -> new IllegalArgumentException("Рецепт не знайдено"));
		model.addAttribute("recipe", recipe);
		return "recipes/view";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, Authentication authentication) {
		User user = getCurrentUser(authentication);
		recipeService.delete(user, id);
		return "redirect:/recipes";
	}

	@GetMapping("/analytics")
	public String analytics(Authentication authentication, Model model) {
		User user = getCurrentUser(authentication);
		RecipeService.RecipeStats stats = recipeService.getStats(user);
		model.addAttribute("stats", stats);
		model.addAttribute("recentRecipes", recipeService.findAllForUser(user).stream().limit(5).toList());
		return "recipes/analytics";
	}

	@GetMapping("/calendar")
	public String calendar(
		@RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate weekStart,
		Authentication authentication,
		Model model
	) {
		User user = getCurrentUser(authentication);
		model.addAttribute("recipes", recipeService.findAllForUser(user));
		
		// Загружаем meal plans для текущей недели
		if (weekStart == null) {
			weekStart = java.time.LocalDate.now().with(java.time.DayOfWeek.MONDAY);
		}
		java.util.List<MealPlanDto> mealPlans = mealPlanService.getMealPlansForWeek(user, weekStart);
		model.addAttribute("mealPlans", mealPlans);
		model.addAttribute("weekStart", weekStart);
		
		// Генерируем список дней недели
		java.util.List<java.time.LocalDate> weekDays = weekStart.datesUntil(weekStart.plusDays(7))
			.collect(java.util.stream.Collectors.toList());
		model.addAttribute("weekDays", weekDays);
		
		return "recipes/calendar";
	}

	@GetMapping("/shopping-list")
	public String shoppingList(
		@RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate weekStart,
		Authentication authentication,
		Model model
	) {
		User user = getCurrentUser(authentication);
		
		// Определяем неделю
		if (weekStart == null) {
			weekStart = java.time.LocalDate.now().with(java.time.DayOfWeek.MONDAY);
		}
		model.addAttribute("weekStart", weekStart);
		
		// Генерируем список покупок
		java.util.List<ShoppingListItemDto> shoppingList = mealPlanService.generateShoppingList(user, weekStart);
		model.addAttribute("shoppingList", shoppingList);
		
		// Загружаем meal plans для отображения информации о неделе
		java.util.List<MealPlanDto> mealPlans = mealPlanService.getMealPlansForWeek(user, weekStart);
		model.addAttribute("mealPlans", mealPlans);
		
		return "recipes/shopping-list";
	}

	private User getCurrentUser(Authentication authentication) {
		String username = Optional.ofNullable(authentication)
			.map(Authentication::getName)
			.orElseThrow(() -> new IllegalStateException("Користувач не авторизований"));
		return userService.findByUsername(username)
			.orElseThrow(() -> new IllegalStateException("Користувача не знайдено"));
	}
}


