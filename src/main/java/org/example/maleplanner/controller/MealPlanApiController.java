package org.example.maleplanner.controller;

import org.example.maleplanner.entity.MealPlan;
import org.example.maleplanner.entity.MealType;
import org.example.maleplanner.entity.User;
import org.example.maleplanner.service.MealPlanService;
import org.example.maleplanner.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/api/meal-plans")
@PreAuthorize("isAuthenticated()")
public class MealPlanApiController {

	private final MealPlanService mealPlanService;
	private final UserService userService;

	public MealPlanApiController(MealPlanService mealPlanService, UserService userService) {
		this.mealPlanService = mealPlanService;
		this.userService = userService;
	}

	@PostMapping
	public ResponseEntity<?> create(
		@RequestParam Long recipeId,
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
		@RequestParam MealType mealType,
		Authentication authentication
	) {
		try {
			User user = getCurrentUser(authentication);
			MealPlan mealPlan = mealPlanService.create(user, recipeId, date, mealType);
			// Загружаем рецепт для получения имени
			org.example.maleplanner.entity.Recipe recipe = mealPlan.getRecipe();
			return ResponseEntity.ok().body(new MealPlanResponse(mealPlan.getId(), recipe.getName()));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> delete(@PathVariable Long id, Authentication authentication) {
		try {
			User user = getCurrentUser(authentication);
			mealPlanService.delete(user, id);
			return ResponseEntity.ok().build();
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(e.getMessage()));
		}
	}

	private User getCurrentUser(Authentication authentication) {
		String username = Optional.ofNullable(authentication)
			.map(Authentication::getName)
			.orElseThrow(() -> new IllegalStateException("Користувач не авторизований"));
		return userService.findByUsername(username)
			.orElseThrow(() -> new IllegalStateException("Користувача не знайдено"));
	}

	private record MealPlanResponse(Long id, String recipeName) {}
	private record ErrorResponse(String message) {}
}

