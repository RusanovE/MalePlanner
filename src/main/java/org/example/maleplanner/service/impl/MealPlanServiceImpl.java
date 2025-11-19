package org.example.maleplanner.service.impl;

import lombok.AllArgsConstructor;
import org.example.maleplanner.dto.MealPlanDto;
import org.example.maleplanner.dto.ShoppingListItemDto;
import org.example.maleplanner.entity.Ingredient;
import org.example.maleplanner.entity.MealPlan;
import org.example.maleplanner.entity.MealType;
import org.example.maleplanner.entity.Recipe;
import org.example.maleplanner.entity.User;
import org.example.maleplanner.repository.MealPlanRepository;
import org.example.maleplanner.repository.RecipeRepository;
import org.example.maleplanner.service.MealPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
@AllArgsConstructor
public class MealPlanServiceImpl implements MealPlanService {

	private final MealPlanRepository mealPlanRepository;
	private final RecipeRepository recipeRepository;

	@Override
	public MealPlan create(User user, Long recipeId, LocalDate date, MealType mealType) {
		Recipe recipe = recipeRepository.findByIdAndUser(recipeId, user)
			.orElseThrow(() -> new IllegalArgumentException("Рецепт не знайдено"));
		
		// Проверяем, не существует ли уже такая запись
		mealPlanRepository.findByUserAndRecipeIdAndDateAndMealType(user, recipeId, date, mealType)
			.ifPresent(existing -> {
				throw new IllegalArgumentException("Цей рецепт вже додано на цей прийом їжі");
			});

		MealPlan mealPlan = MealPlan.builder()
			.user(user)
			.recipe(recipe)
			.date(date)
			.mealType(mealType)
			.build();

		return mealPlanRepository.save(mealPlan);
	}

	@Override
	@Transactional
	public void delete(User user, Long mealPlanId) {
		MealPlan mealPlan = mealPlanRepository.findById(mealPlanId)
			.orElseThrow(() -> new IllegalArgumentException("План прийому їжі не знайдено"));
		
		if (!mealPlan.getUser().getId().equals(user.getId())) {
			throw new IllegalArgumentException("Немає доступу до цього плану");
		}
		
		mealPlanRepository.delete(mealPlan);
	}

	@Override
	@Transactional(readOnly = true)
	public List<MealPlanDto> getMealPlansForWeek(User user, LocalDate weekStart) {
		LocalDate weekEnd = weekStart.plusDays(6);
		List<MealPlan> mealPlans = mealPlanRepository.findAllByUserAndDateBetween(user, weekStart, weekEnd);
		return mealPlans.stream()
			.map(this::mapToDto)
			.collect(Collectors.toList());
	}

	@Override
	@Transactional(readOnly = true)
	public List<MealPlanDto> getMealPlansForDate(User user, LocalDate date) {
		List<MealPlan> mealPlans = mealPlanRepository.findAllByUserAndDateBetween(user, date, date);
		return mealPlans.stream()
			.map(this::mapToDto)
			.collect(Collectors.toList());
	}

	@Override
	@Transactional(readOnly = true)
	public List<ShoppingListItemDto> generateShoppingList(User user, LocalDate weekStart) {
		LocalDate weekEnd = weekStart.plusDays(6);
		List<MealPlan> mealPlans = mealPlanRepository.findAllByUserAndDateBetween(user, weekStart, weekEnd);
		
		// Map для группировки ингредиентов: название -> список количеств
		Map<String, List<String>> ingredientMap = new LinkedHashMap<>();
		// Map для подсчета вхождений ингредиентов
		Map<String, Integer> occurrenceMap = new LinkedHashMap<>();
		
		// Собираем все ингредиенты из всех рецептов в meal plans
		for (MealPlan mealPlan : mealPlans) {
			Recipe recipe = mealPlan.getRecipe();
			// Загружаем рецепт с ингредиентами (если они lazy, загружаем явно)
			Recipe fullRecipe = recipeRepository.findById(recipe.getId())
				.orElse(recipe);
			
			// Инициализируем коллекцию ингредиентов, если она lazy
			if (fullRecipe.getIngredients() != null) {
				int ingredientCount = fullRecipe.getIngredients().size(); // Это загрузит коллекцию
				for (Ingredient ingredient : fullRecipe.getIngredients()) {
					String name = ingredient.getName().trim();
					String quantity = ingredient.getQuantity() != null && !ingredient.getQuantity().isBlank() 
						? ingredient.getQuantity().trim() 
						: null;
					
					ingredientMap.computeIfAbsent(name, k -> new ArrayList<>());
					occurrenceMap.put(name, occurrenceMap.getOrDefault(name, 0) + 1);
					if (quantity != null && !quantity.isBlank()) {
						ingredientMap.get(name).add(quantity);
					}
				}
			}
		}
		
		// Преобразуем в DTO и пытаемся суммировать количества
		return ingredientMap.entrySet().stream()
			.map(entry -> {
				String name = entry.getKey();
				List<String> quantities = entry.getValue();
				
				// Пытаемся суммировать количества
				String combinedQuantity = combineQuantities(quantities);
				
				// Фильтруем пустые количества
				List<String> nonEmptyQuantities = quantities.stream()
					.filter(q -> q != null && !q.isBlank())
					.collect(Collectors.toList());
				
				return ShoppingListItemDto.builder()
					.ingredientName(name)
					.quantities(nonEmptyQuantities.isEmpty() ? new ArrayList<>() : new ArrayList<>(nonEmptyQuantities))
					.combinedQuantity(combinedQuantity)
					.occurrenceCount(occurrenceMap.getOrDefault(name, 1))
					.build();
			})
			.sorted(Comparator.comparing(ShoppingListItemDto::getIngredientName))
			.collect(Collectors.toList());
	}
	
	/**
	 * Пытается объединить количества ингредиентов.
	 * Если все количества - просто числа, суммирует их.
	 * Если есть единицы измерения, пытается суммировать числа с одинаковыми единицами.
	 * Иначе возвращает все варианты через запятую.
	 */
	private String combineQuantities(List<String> quantities) {
		if (quantities == null || quantities.isEmpty()) {
			return null;
		}
		
		if (quantities.size() == 1) {
			return quantities.get(0);
		}
		
		// Пытаемся парсить числа
		List<Double> numbers = new ArrayList<>();
		List<String> units = new ArrayList<>();
		boolean allNumeric = true;
		
		for (String qty : quantities) {
			if (qty == null || qty.isBlank()) {
				continue;
			}
			
			// Пытаемся извлечь число и единицу измерения
			String trimmed = qty.trim();
			// Простой парсинг: ищем число в начале строки
			String[] parts = trimmed.split("\\s+", 2);
			try {
				double num = Double.parseDouble(parts[0].replace(",", "."));
				numbers.add(num);
				if (parts.length > 1) {
					units.add(parts[1]);
				} else {
					units.add("");
				}
			} catch (NumberFormatException e) {
				allNumeric = false;
				break;
			}
		}
		
		// Если все количества - числа
		if (allNumeric && !numbers.isEmpty()) {
			// Проверяем, одинаковые ли единицы измерения
			Set<String> uniqueUnits = new HashSet<>(units);
			if (uniqueUnits.size() == 1) {
				double sum = numbers.stream().mapToDouble(Double::doubleValue).sum();
				String unit = uniqueUnits.iterator().next();
				// Форматируем число (убираем .0 если целое)
				String formattedSum = sum == (long) sum 
					? String.valueOf((long) sum) 
					: String.format("%.2f", sum).replaceAll("0+$", "").replaceAll("\\.$", "");
				return unit.isEmpty() ? formattedSum : formattedSum + " " + unit;
			} else if (uniqueUnits.size() > 1) {
				// Разные единицы - группируем по единицам
				Map<String, Double> unitSums = new LinkedHashMap<>();
				for (int i = 0; i < numbers.size(); i++) {
					String unit = units.get(i);
					unitSums.put(unit, unitSums.getOrDefault(unit, 0.0) + numbers.get(i));
				}
				return unitSums.entrySet().stream()
					.map(e -> {
						String val = e.getValue() == (long) e.getValue().doubleValue()
							? String.valueOf((long) e.getValue().doubleValue())
							: String.format("%.2f", e.getValue()).replaceAll("0+$", "").replaceAll("\\.$", "");
						return e.getKey().isEmpty() ? val : val + " " + e.getKey();
					})
					.collect(Collectors.joining(", "));
			}
		}
		
		// Если не удалось суммировать, возвращаем все варианты
		Set<String> uniqueQuantities = new LinkedHashSet<>(quantities);
		return String.join(", ", uniqueQuantities);
	}

	private MealPlanDto mapToDto(MealPlan mealPlan) {
		return MealPlanDto.builder()
			.id(mealPlan.getId())
			.recipeId(mealPlan.getRecipe().getId())
			.recipeName(mealPlan.getRecipe().getName())
			.date(mealPlan.getDate())
			.mealType(mealPlan.getMealType())
			.build();
	}
}

