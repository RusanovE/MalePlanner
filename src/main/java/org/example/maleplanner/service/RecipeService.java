package org.example.maleplanner.service;

import org.example.maleplanner.dto.RecipeDto;
import org.example.maleplanner.entity.Recipe;
import org.example.maleplanner.entity.User;

import java.util.List;
import java.util.Optional;

public interface RecipeService {
	Recipe create(User user, RecipeDto dto);
	Optional<Recipe> findByIdForUser(Long id, User user);
	List<Recipe> findAllForUser(User user);
	Recipe update(User user, Long id, RecipeDto dto);
	void delete(User user, Long id);
	RecipeDto mapToDto(Recipe recipe);
	RecipeDto prepareNewRecipeDto();
	RecipeStats getStats(User user);

	record RecipeStats(long totalRecipes, long totalIngredients, double avgIngredientsPerRecipe) {}
}


