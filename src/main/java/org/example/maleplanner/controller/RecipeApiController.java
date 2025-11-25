package org.example.maleplanner.controller;

import org.example.maleplanner.entity.User;
import org.example.maleplanner.service.RecipeService;
import org.example.maleplanner.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recipes")
@PreAuthorize("isAuthenticated()")
public class RecipeApiController {

	private final RecipeService recipeService;
	private final UserService userService;

	public RecipeApiController(RecipeService recipeService, UserService userService) {
		this.recipeService = recipeService;
		this.userService = userService;
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Long id, Authentication authentication) {
		User user = getCurrentUser(authentication);
		recipeService.delete(user, id);
		return ResponseEntity.ok().body("<!-- deleted -->");
	}

	private User getCurrentUser(Authentication authentication) {
		if (authentication == null) {
			throw new IllegalStateException("Користувач не авторизований");
		}
		String username = authentication.getName();
		if (username == null || username.isEmpty()) {
			throw new IllegalStateException("Користувач не авторизований");
		}
		return userService.findByUsername(username)
			.orElseThrow(() -> new IllegalStateException("Користувача не знайдено"));
	}

}

