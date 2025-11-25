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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeServiceImplTest {

	@Mock
	private RecipeRepository recipeRepository;

	@Mock
	private IngredientRepository ingredientRepository;

	@Mock
	private MealPlanRepository mealPlanRepository;

	@InjectMocks
	private RecipeServiceImpl recipeService;

	private User testUser;
	private Recipe testRecipe;
	private RecipeDto testRecipeDto;

	@BeforeEach
	void setUp() {
		testUser = User.builder()
			.id(1L)
			.username("testuser")
			.password("encoded")
			.role("USER")
			.enabled(true)
			.build();

		testRecipe = Recipe.builder()
			.id(1L)
			.user(testUser)
			.name("Test Recipe")
			.description("Test Description")
			.instructions("Test Instructions")
			.createdAt(LocalDateTime.now())
			.updatedAt(LocalDateTime.now())
			.ingredients(new ArrayList<>())
			.build();

		testRecipeDto = new RecipeDto();
		testRecipeDto.setName("Test Recipe");
		testRecipeDto.setDescription("Test Description");
		testRecipeDto.setInstructions("Test Instructions");
		List<IngredientDto> ingredients = new ArrayList<>();
		IngredientDto ingredient1 = new IngredientDto();
		ingredient1.setName("Ingredient 1");
		ingredient1.setQuantity("100g");
		ingredients.add(ingredient1);
		testRecipeDto.setIngredients(ingredients);
	}

	@Test
	void testCreate_ShouldCreateRecipeWithIngredients() {
		when(recipeRepository.save(any(Recipe.class))).thenAnswer(invocation -> {
			Recipe recipe = invocation.getArgument(0);
			recipe.setId(1L);
			return recipe;
		});

		Recipe result = recipeService.create(testUser, testRecipeDto);

		assertNotNull(result);
		assertEquals("Test Recipe", result.getName());
		assertEquals(testUser, result.getUser());
		assertNotNull(result.getCreatedAt());
		assertNotNull(result.getUpdatedAt());
		assertFalse(result.getIngredients().isEmpty());
		assertEquals("Ingredient 1", result.getIngredients().get(0).getName());
		verify(recipeRepository, times(1)).save(any(Recipe.class));
	}

	@Test
	void testFindByIdForUser_WhenRecipeExists_ShouldReturnRecipe() {
		when(recipeRepository.findByIdAndUser(1L, testUser))
			.thenReturn(Optional.of(testRecipe));

		Optional<Recipe> result = recipeService.findByIdForUser(1L, testUser);

		assertTrue(result.isPresent());
		assertEquals(testRecipe, result.get());
		verify(recipeRepository, times(1)).findByIdAndUser(1L, testUser);
	}

	@Test
	void testFindByIdForUser_WhenRecipeNotExists_ShouldReturnEmpty() {
		when(recipeRepository.findByIdAndUser(1L, testUser))
			.thenReturn(Optional.empty());

		Optional<Recipe> result = recipeService.findByIdForUser(1L, testUser);

		assertFalse(result.isPresent());
		verify(recipeRepository, times(1)).findByIdAndUser(1L, testUser);
	}

	@Test
	void testFindAllForUser_ShouldReturnListOfRecipes() {
		List<Recipe> recipes = List.of(testRecipe);
		when(recipeRepository.findAllByUserOrderByCreatedAtDesc(testUser))
			.thenReturn(recipes);

		List<Recipe> result = recipeService.findAllForUser(testUser);

		assertEquals(1, result.size());
		assertEquals(testRecipe, result.get(0));
		verify(recipeRepository, times(1)).findAllByUserOrderByCreatedAtDesc(testUser);
	}

	@Test
	void testUpdate_WhenRecipeExists_ShouldUpdateRecipe() {
		RecipeDto updateDto = new RecipeDto();
		updateDto.setName("Updated Recipe");
		updateDto.setDescription("Updated Description");
		updateDto.setInstructions("Updated Instructions");
		updateDto.setIngredients(new ArrayList<>());

		when(recipeRepository.findByIdAndUser(1L, testUser))
			.thenReturn(Optional.of(testRecipe));
		when(recipeRepository.save(any(Recipe.class))).thenReturn(testRecipe);

		Recipe result = recipeService.update(testUser, 1L, updateDto);

		assertNotNull(result);
		assertEquals("Updated Recipe", result.getName());
		assertEquals("Updated Description", result.getDescription());
		assertNotNull(result.getUpdatedAt());
		verify(recipeRepository, times(1)).findByIdAndUser(1L, testUser);
		verify(recipeRepository, times(1)).save(testRecipe);
	}

	@Test
	void testUpdate_WhenRecipeNotExists_ShouldThrowException() {
		when(recipeRepository.findByIdAndUser(1L, testUser))
			.thenReturn(Optional.empty());

		assertThrows(IllegalArgumentException.class, () -> {
			recipeService.update(testUser, 1L, testRecipeDto);
		});

		verify(recipeRepository, times(1)).findByIdAndUser(1L, testUser);
		verify(recipeRepository, never()).save(any());
	}

	@Test
	void testDelete_WhenRecipeExists_ShouldDeleteRecipe() {
		when(recipeRepository.findByIdAndUser(1L, testUser))
			.thenReturn(Optional.of(testRecipe));
		doNothing().when(mealPlanRepository).deleteByRecipeId(1L);
		doNothing().when(recipeRepository).delete(testRecipe);

		recipeService.delete(testUser, 1L);

		verify(mealPlanRepository, times(1)).deleteByRecipeId(1L);
		verify(recipeRepository, times(1)).delete(testRecipe);
	}

	@Test
	void testDelete_WhenRecipeNotExists_ShouldThrowException() {
		when(recipeRepository.findByIdAndUser(1L, testUser))
			.thenReturn(Optional.empty());

		assertThrows(IllegalArgumentException.class, () -> {
			recipeService.delete(testUser, 1L);
		});

		verify(mealPlanRepository, never()).deleteByRecipeId(any());
		verify(recipeRepository, never()).delete(any());
	}

	@Test
	void testMapToDto_ShouldMapRecipeToDto() {
		Ingredient ingredient = Ingredient.builder()
			.id(1L)
			.name("Ingredient 1")
			.quantity("100g")
			.recipe(testRecipe)
			.build();
		testRecipe.getIngredients().add(ingredient);

		RecipeDto result = recipeService.mapToDto(testRecipe);

		assertNotNull(result);
		assertEquals(testRecipe.getId(), result.getId());
		assertEquals(testRecipe.getName(), result.getName());
		assertEquals(testRecipe.getDescription(), result.getDescription());
		assertEquals(testRecipe.getInstructions(), result.getInstructions());
		assertFalse(result.getIngredients().isEmpty());
		assertEquals("Ingredient 1", result.getIngredients().get(0).getName());
	}

	@Test
	void testPrepareNewRecipeDto_ShouldReturnDtoWithEmptyIngredients() {
		RecipeDto result = recipeService.prepareNewRecipeDto();

		assertNotNull(result);
		assertNotNull(result.getIngredients());
		assertEquals(3, result.getIngredients().size());
	}

	@Test
	void testGetStats_ShouldCalculateStats() {
		when(recipeRepository.countByUser(testUser)).thenReturn(5L);
		when(ingredientRepository.countByRecipe_User(testUser)).thenReturn(15L);

		RecipeService.RecipeStats stats = recipeService.getStats(testUser);

		assertEquals(5L, stats.totalRecipes());
		assertEquals(15L, stats.totalIngredients());
		assertEquals(3.0, stats.avgIngredientsPerRecipe());
	}

	@Test
	void testGetStats_WhenNoRecipes_ShouldReturnZeroAverage() {
		when(recipeRepository.countByUser(testUser)).thenReturn(0L);
		when(ingredientRepository.countByRecipe_User(testUser)).thenReturn(0L);

		RecipeService.RecipeStats stats = recipeService.getStats(testUser);

		assertEquals(0L, stats.totalRecipes());
		assertEquals(0L, stats.totalIngredients());
		assertEquals(0.0, stats.avgIngredientsPerRecipe());
	}
}

