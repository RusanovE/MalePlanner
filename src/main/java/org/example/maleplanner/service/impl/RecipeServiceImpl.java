package org.example.maleplanner.service.impl;

import org.example.maleplanner.dto.IngredientDto;
import org.example.maleplanner.dto.RecipeDto;
import org.example.maleplanner.entity.Ingredient;
import org.example.maleplanner.entity.Recipe;
import org.example.maleplanner.entity.User;
import org.example.maleplanner.repository.IngredientRepository;
import org.example.maleplanner.repository.MealPlanRepository;
import org.example.maleplanner.repository.RecipeRepository;
import org.example.maleplanner.service.RecipeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class RecipeServiceImpl implements RecipeService {

	private final RecipeRepository recipeRepository;
	private final IngredientRepository ingredientRepository;
	private final MealPlanRepository mealPlanRepository;

	public RecipeServiceImpl(RecipeRepository recipeRepository, IngredientRepository ingredientRepository, MealPlanRepository mealPlanRepository) {
		this.recipeRepository = recipeRepository;
		this.ingredientRepository = ingredientRepository;
		this.mealPlanRepository = mealPlanRepository;
	}

	@Override
	public Recipe create(User user, RecipeDto dto) {
		Recipe recipe = mapToEntity(dto);
		recipe.setUser(user);
		LocalDateTime now = LocalDateTime.now();
		recipe.setCreatedAt(now);
		recipe.setUpdatedAt(now);
		attachIngredients(recipe, dto);
		return recipeRepository.save(recipe);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Recipe> findByIdForUser(Long id, User user) {
		return recipeRepository.findByIdAndUser(id, user);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Recipe> findAllForUser(User user) {
		return recipeRepository.findAllByUserOrderByCreatedAtDesc(user);
	}

	@Override
	public Recipe update(User user, Long id, RecipeDto dto) {
		Recipe recipe = recipeRepository.findByIdAndUser(id, user)
			.orElseThrow(() -> new IllegalArgumentException("Рецепт не найдено"));
		recipe.setName(dto.getName());
		recipe.setDescription(dto.getDescription());
		recipe.setInstructions(dto.getInstructions());
		recipe.setUpdatedAt(LocalDateTime.now());
		recipe.clearIngredients();
		attachIngredients(recipe, dto);
		return recipeRepository.save(recipe);
	}

	@Override
	public void delete(User user, Long id) {
		Recipe recipe = recipeRepository.findByIdAndUser(id, user)
			.orElseThrow(() -> new IllegalArgumentException("Рецепт не найдено"));
		
		mealPlanRepository.deleteByRecipeId(id);
		recipeRepository.delete(recipe);
	}

	@Override
	@Transactional(readOnly = true)
	public RecipeDto mapToDto(Recipe recipe) {
		RecipeDto dto = new RecipeDto();
		dto.setId(recipe.getId());
		dto.setName(recipe.getName());
		dto.setDescription(recipe.getDescription());
		dto.setInstructions(recipe.getInstructions());
		dto.setIngredients(
			recipe.getIngredients().stream()
				.map(ingredient -> {
					IngredientDto ingredientDto = new IngredientDto();
					ingredientDto.setId(ingredient.getId());
					ingredientDto.setName(ingredient.getName());
					ingredientDto.setQuantity(ingredient.getQuantity());
					return ingredientDto;
				})
				.collect(Collectors.toList())
		);
		dto.ensureIngredients(Math.max(dto.getIngredients().size(), 3));
		return dto;
	}

	@Override
	public RecipeDto prepareNewRecipeDto() {
		RecipeDto dto = new RecipeDto();
		dto.ensureIngredients(3);
		return dto;
	}

	@Override
	@Transactional(readOnly = true)
	public RecipeStats getStats(User user) {
		long totalRecipes = recipeRepository.countByUser(user);
		long totalIngredients = ingredientRepository.countByRecipe_User(user);
		double avg = totalRecipes == 0 ? 0.0 : (double) totalIngredients / totalRecipes;
		return new RecipeStats(totalRecipes, totalIngredients, avg);
	}

	private Recipe mapToEntity(RecipeDto dto) {
		return Recipe.builder()
			.name(dto.getName())
			.description(dto.getDescription())
			.instructions(dto.getInstructions())
			.build();
	}

	private void attachIngredients(Recipe recipe, RecipeDto dto) {
		List<IngredientDto> ingredientDtos = dto.getIngredients();
		if (ingredientDtos == null) {
			return;
		}
		ingredientDtos.stream()
			.filter(ingredientDto -> ingredientDto.getName() != null && !ingredientDto.getName().isBlank())
			.map(ingredientDto -> Ingredient.builder()
				.name(ingredientDto.getName())
				.quantity(ingredientDto.getQuantity())
				.recipe(recipe)
				.build())
			.forEach(recipe::addIngredient);
	}
}


