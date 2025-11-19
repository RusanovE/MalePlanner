package org.example.maleplanner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IngredientDto {

	private Long id;

	@NotBlank(message = "Назва інгредієнта обов'язкова")
	@Size(max = 120, message = "Максимум 120 символів")
	private String name;

	@Size(max = 120, message = "Максимум 120 символів")
	private String quantity;
}


