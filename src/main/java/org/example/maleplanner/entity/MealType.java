package org.example.maleplanner.entity;

public enum MealType {
	BREAKFAST("Сніданок"),
	LUNCH("Обід"),
	DINNER("Вечеря");

	private final String displayName;

	MealType(String displayName) {
		this.displayName = displayName;
	}

	public String getDisplayName() {
		return displayName;
	}
}

