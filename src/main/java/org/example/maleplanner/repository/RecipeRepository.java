package org.example.maleplanner.repository;

import java.util.List;
import java.util.Optional;
import org.example.maleplanner.entity.Recipe;
import org.example.maleplanner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
	List<Recipe> findAllByUserOrderByCreatedAtDesc(User user);
	Optional<Recipe> findByIdAndUser(Long id, User user);
	long countByUser(User user);
}


