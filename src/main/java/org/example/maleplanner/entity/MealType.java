package org.example.maleplanner.entity;

import lombok.Getter;

@Getter
public enum MealType {
	BREAKFAST("Сніданок"),
	LUNCH("Обід"),
	DINNER("Вечеря");

	private final String displayName;

	MealType(String displayName) {
		this.displayName = displayName;
	}

}



