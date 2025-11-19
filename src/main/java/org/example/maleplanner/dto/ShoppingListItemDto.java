package org.example.maleplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShoppingListItemDto {
	private String ingredientName;
	private List<String> quantities; // Список всех количеств для этого ингредиента
	private String combinedQuantity; // Объединенное количество (если можно суммировать)
	private int occurrenceCount; // Сколько раз встречается этот ингредиент
}

