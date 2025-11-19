package org.example.maleplanner.service;

import org.example.maleplanner.dto.MealPlanDto;
import org.example.maleplanner.dto.ShoppingListItemDto;
import org.example.maleplanner.entity.MealPlan;
import org.example.maleplanner.entity.MealType;
import org.example.maleplanner.entity.User;

import java.time.LocalDate;
import java.util.List;

public interface MealPlanService {
	MealPlan create(User user, Long recipeId, LocalDate date, MealType mealType);
	void delete(User user, Long mealPlanId);
	List<MealPlanDto> getMealPlansForWeek(User user, LocalDate weekStart);
	List<MealPlanDto> getMealPlansForDate(User user, LocalDate date);
	List<ShoppingListItemDto> generateShoppingList(User user, LocalDate weekStart);
}

