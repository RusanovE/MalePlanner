package org.example.maleplanner.service.impl;

import java.util.List;
import java.util.Optional;

import lombok.AllArgsConstructor;
import org.example.maleplanner.dto.UserDto;
import org.example.maleplanner.entity.User;
import org.example.maleplanner.repository.UserRepository;
import org.example.maleplanner.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@AllArgsConstructor
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

//	public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
//		this.userRepository = userRepository;
//		this.passwordEncoder = passwordEncoder;
//	}

	@Override
	@Transactional
	public User create(UserDto dto) {
		if (userRepository.existsByUsername(dto.getUsername())) {
			throw new IllegalArgumentException("Username already exists");
		}
		User user = User.builder()
			.username(dto.getUsername())
			.password(passwordEncoder.encode(dto.getPassword()))
			.role(dto.getRole() != null ? dto.getRole() : "USER")
			.enabled(dto.getEnabled() != null ? dto.getEnabled() : true)
			.build();
		return userRepository.save(user);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<User> getById(Long id) {
		return userRepository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<User> getAll() {
		return userRepository.findAll();
	}

	@Override
	@Transactional
	public User update(Long id, UserDto dto) {
		User user = userRepository.findById(id)
			.orElseThrow(() -> new IllegalArgumentException("User not found"));
		if (dto.getUsername() != null && !dto.getUsername().isBlank() && !dto.getUsername().equals(user.getUsername())) {
			if (userRepository.existsByUsername(dto.getUsername())) {
				throw new IllegalArgumentException("Username already exists");
			}
			user.setUsername(dto.getUsername());
		}
		if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
			user.setPassword(passwordEncoder.encode(dto.getPassword()));
		}
		if (dto.getRole() != null) {
			user.setRole(dto.getRole());
		}
		if (dto.getEnabled() != null) {
			user.setEnabled(dto.getEnabled());
		}
		return userRepository.save(user);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		userRepository.deleteById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<User> findByUsername(String username) {
		return userRepository.findByUsername(username);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByUsername(String username) {
		return userRepository.existsByUsername(username);
	}
}



