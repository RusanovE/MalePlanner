package org.example.maleplanner.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class RecipeDto {

	private Long id;

	@NotBlank(message = "Назва рецепта обов'язкова")
	@Size(max = 150, message = "Максимум 150 символів")
	private String name;

	@Size(max = 500, message = "Максимум 500 символів")
	private String description;

	@Size(max = 2000, message = "Максимум 2000 символів")
	private String instructions;

	@Valid
	private List<IngredientDto> ingredients = new ArrayList<>();

	public void ensureIngredients(int count) {
		while (ingredients.size() < count) {
			ingredients.add(new IngredientDto());
		}
	}
}


