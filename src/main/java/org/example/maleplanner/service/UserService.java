package org.example.maleplanner.service;

import java.util.List;
import java.util.Optional;
import org.example.maleplanner.dto.UserDto;
import org.example.maleplanner.entity.User;

public interface UserService {
	User create(UserDto dto);
	Optional<User> getById(Long id);
	List<User> getAll();
	User update(Long id, UserDto dto);
	void delete(Long id);
	Optional<User> findByUsername(String username);
	boolean existsByUsername(String username);
}
