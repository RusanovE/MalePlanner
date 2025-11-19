package org.example.maleplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.maleplanner.entity.MealType;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealPlanDto {
	private Long id;
	private Long recipeId;
	private String recipeName;
	private LocalDate date;
	private MealType mealType;
}

