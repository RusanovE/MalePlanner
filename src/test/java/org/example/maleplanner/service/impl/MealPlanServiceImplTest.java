package org.example.maleplanner.service.impl;

import org.example.maleplanner.dto.MealPlanDto;
import org.example.maleplanner.dto.ShoppingListItemDto;
import org.example.maleplanner.entity.Ingredient;
import org.example.maleplanner.entity.MealPlan;
import org.example.maleplanner.entity.MealType;
import org.example.maleplanner.entity.Recipe;
import org.example.maleplanner.entity.User;
import org.example.maleplanner.repository.MealPlanRepository;
import org.example.maleplanner.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MealPlanServiceImplTest {

	@Mock
	private MealPlanRepository mealPlanRepository;

	@Mock
	private RecipeRepository recipeRepository;

	@InjectMocks
	private MealPlanServiceImpl mealPlanService;

	private User testUser;
	private Recipe testRecipe;
	private MealPlan testMealPlan;
	private LocalDate testDate;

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
			.ingredients(new ArrayList<>())
			.build();

		testDate = LocalDate.of(2024, 1, 15);

		testMealPlan = MealPlan.builder()
			.id(1L)
			.user(testUser)
			.recipe(testRecipe)
			.date(testDate)
			.mealType(MealType.BREAKFAST)
			.build();
	}

	@Test
	void testCreate_WhenRecipeExists_ShouldCreateMealPlan() {
		when(recipeRepository.findByIdAndUser(1L, testUser))
			.thenReturn(Optional.of(testRecipe));
		when(mealPlanRepository.findByUserAndRecipeIdAndDateAndMealType(
			testUser, 1L, testDate, MealType.BREAKFAST))
			.thenReturn(Optional.empty());
		when(mealPlanRepository.save(any(MealPlan.class))).thenReturn(testMealPlan);

		MealPlan result = mealPlanService.create(testUser, 1L, testDate, MealType.BREAKFAST);

		assertNotNull(result);
		assertEquals(testUser, result.getUser());
		assertEquals(testRecipe, result.getRecipe());
		assertEquals(testDate, result.getDate());
		assertEquals(MealType.BREAKFAST, result.getMealType());
		verify(mealPlanRepository, times(1)).save(any(MealPlan.class));
	}

	@Test
	void testCreate_WhenRecipeNotExists_ShouldThrowException() {
		when(recipeRepository.findByIdAndUser(1L, testUser))
			.thenReturn(Optional.empty());

		assertThrows(IllegalArgumentException.class, () -> {
			mealPlanService.create(testUser, 1L, testDate, MealType.BREAKFAST);
		});

		verify(mealPlanRepository, never()).save(any());
	}

	@Test
	void testCreate_WhenMealPlanAlreadyExists_ShouldThrowException() {
		when(recipeRepository.findByIdAndUser(1L, testUser))
			.thenReturn(Optional.of(testRecipe));
		when(mealPlanRepository.findByUserAndRecipeIdAndDateAndMealType(
			testUser, 1L, testDate, MealType.BREAKFAST))
			.thenReturn(Optional.of(testMealPlan));

		assertThrows(IllegalArgumentException.class, () -> {
			mealPlanService.create(testUser, 1L, testDate, MealType.BREAKFAST);
		});

		verify(mealPlanRepository, never()).save(any());
	}

	@Test
	void testDelete_WhenMealPlanExistsAndBelongsToUser_ShouldDeleteMealPlan() {
		when(mealPlanRepository.findById(1L))
			.thenReturn(Optional.of(testMealPlan));
		doNothing().when(mealPlanRepository).delete(testMealPlan);

		mealPlanService.delete(testUser, 1L);

		verify(mealPlanRepository, times(1)).delete(testMealPlan);
	}

	@Test
	void testDelete_WhenMealPlanNotExists_ShouldThrowException() {
		when(mealPlanRepository.findById(1L))
			.thenReturn(Optional.empty());

		assertThrows(IllegalArgumentException.class, () -> {
			mealPlanService.delete(testUser, 1L);
		});

		verify(mealPlanRepository, never()).delete(any());
	}

	@Test
	void testDelete_WhenMealPlanBelongsToDifferentUser_ShouldThrowException() {
		User otherUser = User.builder()
			.id(2L)
			.username("otheruser")
			.password("encoded")
			.role("USER")
			.enabled(true)
			.build();

		when(mealPlanRepository.findById(1L))
			.thenReturn(Optional.of(testMealPlan));

		assertThrows(IllegalArgumentException.class, () -> {
			mealPlanService.delete(otherUser, 1L);
		});

		verify(mealPlanRepository, never()).delete(any());
	}

	@Test
	void testGetMealPlansForWeek_ShouldReturnListOfMealPlans() {
		LocalDate weekStart = LocalDate.of(2024, 1, 15);
		List<MealPlan> mealPlans = List.of(testMealPlan);

		when(mealPlanRepository.findAllByUserAndDateBetween(
			testUser, weekStart, weekStart.plusDays(6)))
			.thenReturn(mealPlans);

		List<MealPlanDto> result = mealPlanService.getMealPlansForWeek(testUser, weekStart);

		assertEquals(1, result.size());
		assertEquals(testMealPlan.getId(), result.get(0).getId());
		assertEquals(testRecipe.getId(), result.get(0).getRecipeId());
		assertEquals(testRecipe.getName(), result.get(0).getRecipeName());
	}

	@Test
	void testGetMealPlansForDate_ShouldReturnListOfMealPlans() {
		LocalDate date = LocalDate.of(2024, 1, 15);
		List<MealPlan> mealPlans = List.of(testMealPlan);

		when(mealPlanRepository.findAllByUserAndDateBetween(testUser, date, date))
			.thenReturn(mealPlans);

		List<MealPlanDto> result = mealPlanService.getMealPlansForDate(testUser, date);

		assertEquals(1, result.size());
		assertEquals(testMealPlan.getId(), result.get(0).getId());
	}

	@Test
	void testGenerateShoppingList_ShouldAggregateIngredients() {
		LocalDate weekStart = LocalDate.of(2024, 1, 15);

		Ingredient ingredient1 = Ingredient.builder()
			.id(1L)
			.name("Молоко")
			.quantity("500 мл")
			.recipe(testRecipe)
			.build();

		Ingredient ingredient2 = Ingredient.builder()
			.id(2L)
			.name("Яйця")
			.quantity("6 шт")
			.recipe(testRecipe)
			.build();

		testRecipe.getIngredients().add(ingredient1);
		testRecipe.getIngredients().add(ingredient2);

		when(mealPlanRepository.findAllByUserAndDateBetween(
			testUser, weekStart, weekStart.plusDays(6)))
			.thenReturn(List.of(testMealPlan));
		when(recipeRepository.findById(1L))
			.thenReturn(Optional.of(testRecipe));

		List<ShoppingListItemDto> result = mealPlanService.generateShoppingList(testUser, weekStart);

		assertNotNull(result);
		assertFalse(result.isEmpty());
		assertTrue(result.stream().anyMatch(item -> item.getIngredientName().equals("Молоко")));
		assertTrue(result.stream().anyMatch(item -> item.getIngredientName().equals("Яйця")));
	}

	@Test
	void testGenerateShoppingList_WithMultipleRecipes_ShouldCombineQuantities() {
		LocalDate weekStart = LocalDate.of(2024, 1, 15);

		Recipe recipe2 = Recipe.builder()
			.id(2L)
			.user(testUser)
			.name("Recipe 2")
			.ingredients(new ArrayList<>())
			.build();

		Ingredient ingredient1 = Ingredient.builder()
			.id(1L)
			.name("Молоко")
			.quantity("500 мл")
			.recipe(testRecipe)
			.build();

		Ingredient ingredient2 = Ingredient.builder()
			.id(2L)
			.name("Молоко")
			.quantity("300 мл")
			.recipe(recipe2)
			.build();

		testRecipe.getIngredients().add(ingredient1);
		recipe2.getIngredients().add(ingredient2);

		MealPlan mealPlan2 = MealPlan.builder()
			.id(2L)
			.user(testUser)
			.recipe(recipe2)
			.date(weekStart.plusDays(1))
			.mealType(MealType.LUNCH)
			.build();

		when(mealPlanRepository.findAllByUserAndDateBetween(
			testUser, weekStart, weekStart.plusDays(6)))
			.thenReturn(List.of(testMealPlan, mealPlan2));
		when(recipeRepository.findById(1L)).thenReturn(Optional.of(testRecipe));
		when(recipeRepository.findById(2L)).thenReturn(Optional.of(recipe2));

		List<ShoppingListItemDto> result = mealPlanService.generateShoppingList(testUser, weekStart);

		assertNotNull(result);
		ShoppingListItemDto milkItem = result.stream()
			.filter(item -> item.getIngredientName().equals("Молоко"))
			.findFirst()
			.orElse(null);

		assertNotNull(milkItem);
		assertEquals(2, milkItem.getOccurrenceCount());
		assertTrue(milkItem.getQuantities().contains("500 мл"));
		assertTrue(milkItem.getQuantities().contains("300 мл"));
	}

	@Test
	void testGenerateShoppingList_WithEmptyMealPlans_ShouldReturnEmptyList() {
		LocalDate weekStart = LocalDate.of(2024, 1, 15);

		when(mealPlanRepository.findAllByUserAndDateBetween(
			testUser, weekStart, weekStart.plusDays(6)))
			.thenReturn(List.of());

		List<ShoppingListItemDto> result = mealPlanService.generateShoppingList(testUser, weekStart);

		assertNotNull(result);
		assertTrue(result.isEmpty());
	}
}

