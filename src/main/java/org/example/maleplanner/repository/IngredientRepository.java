package org.example.maleplanner.repository;

import org.example.maleplanner.entity.Ingredient;
import org.example.maleplanner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
	long countByRecipe_User(User user);
}


