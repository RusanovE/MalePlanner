package org.example.maleplanner.repository;

import org.example.maleplanner.entity.MealPlan;
import org.example.maleplanner.entity.MealType;
import org.example.maleplanner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MealPlanRepository extends JpaRepository<MealPlan, Long> {
	List<MealPlan> findAllByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);
	List<MealPlan> findAllByUserAndDateAndMealType(User user, LocalDate date, MealType mealType);
	Optional<MealPlan> findByUserAndRecipeIdAndDateAndMealType(User user, Long recipeId, LocalDate date, MealType mealType);
	void deleteByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);
	void deleteByRecipeId(Long recipeId);
}

