package org.example.maleplanner.service.impl;

import org.example.maleplanner.dto.UserDto;
import org.example.maleplanner.entity.User;
import org.example.maleplanner.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private UserServiceImpl userService;

	private User testUser;
	private UserDto testUserDto;

	@BeforeEach
	void setUp() {
		testUser = User.builder()
			.id(1L)
			.username("testuser")
			.password("encodedPassword")
			.role("USER")
			.enabled(true)
			.build();

		testUserDto = new UserDto();
		testUserDto.setUsername("testuser");
		testUserDto.setPassword("plainPassword");
		testUserDto.setRole("USER");
		testUserDto.setEnabled(true);
	}

	@Test
	void testCreate_WhenUsernameNotExists_ShouldCreateUser() {
		when(userRepository.existsByUsername("testuser")).thenReturn(false);
		when(passwordEncoder.encode("plainPassword")).thenReturn("encodedPassword");
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
			User user = invocation.getArgument(0);
			user.setId(1L);
			return user;
		});

		User result = userService.create(testUserDto);

		assertNotNull(result);
		assertEquals("testuser", result.getUsername());
		assertEquals("encodedPassword", result.getPassword());
		assertEquals("USER", result.getRole());
		assertTrue(result.isEnabled());
		verify(userRepository, times(1)).existsByUsername("testuser");
		verify(passwordEncoder, times(1)).encode("plainPassword");
		verify(userRepository, times(1)).save(any(User.class));
	}

	@Test
	void testCreate_WhenUsernameExists_ShouldThrowException() {
		when(userRepository.existsByUsername("testuser")).thenReturn(true);

		assertThrows(IllegalArgumentException.class, () -> {
			userService.create(testUserDto);
		});

		verify(userRepository, times(1)).existsByUsername("testuser");
		verify(userRepository, never()).save(any());
	}

	@Test
	void testCreate_WhenRoleNotProvided_ShouldUseDefaultRole() {
		testUserDto.setRole(null);
		when(userRepository.existsByUsername("testuser")).thenReturn(false);
		when(passwordEncoder.encode("plainPassword")).thenReturn("encodedPassword");
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
			User user = invocation.getArgument(0);
			user.setId(1L);
			return user;
		});

		User result = userService.create(testUserDto);

		assertEquals("USER", result.getRole());
	}

	@Test
	void testGetById_WhenUserExists_ShouldReturnUser() {
		when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

		Optional<User> result = userService.getById(1L);

		assertTrue(result.isPresent());
		assertEquals(testUser, result.get());
		verify(userRepository, times(1)).findById(1L);
	}

	@Test
	void testGetById_WhenUserNotExists_ShouldReturnEmpty() {
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		Optional<User> result = userService.getById(1L);

		assertFalse(result.isPresent());
		verify(userRepository, times(1)).findById(1L);
	}

	@Test
	void testGetAll_ShouldReturnListOfUsers() {
		List<User> users = List.of(testUser);
		when(userRepository.findAll()).thenReturn(users);

		List<User> result = userService.getAll();

		assertEquals(1, result.size());
		assertEquals(testUser, result.get(0));
		verify(userRepository, times(1)).findAll();
	}

	@Test
	void testUpdate_WhenUserExists_ShouldUpdateUser() {
		UserDto updateDto = new UserDto();
		updateDto.setUsername("updateduser");
		updateDto.setPassword("newPassword");
		updateDto.setRole("ADMIN");
		updateDto.setEnabled(false);

		when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
		when(userRepository.existsByUsername("updateduser")).thenReturn(false);
		when(passwordEncoder.encode("newPassword")).thenReturn("newEncodedPassword");
		when(userRepository.save(any(User.class))).thenReturn(testUser);

		User result = userService.update(1L, updateDto);

		assertNotNull(result);
		verify(userRepository, times(1)).findById(1L);
		verify(userRepository, times(1)).existsByUsername("updateduser");
		verify(passwordEncoder, times(1)).encode("newPassword");
		verify(userRepository, times(1)).save(testUser);
	}

	@Test
	void testUpdate_WhenUserNotExists_ShouldThrowException() {
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(IllegalArgumentException.class, () -> {
			userService.update(1L, testUserDto);
		});

		verify(userRepository, times(1)).findById(1L);
		verify(userRepository, never()).save(any());
	}

	@Test
	void testUpdate_WhenUsernameAlreadyExists_ShouldThrowException() {
		UserDto updateDto = new UserDto();
		updateDto.setUsername("existinguser");

		when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
		when(userRepository.existsByUsername("existinguser")).thenReturn(true);

		assertThrows(IllegalArgumentException.class, () -> {
			userService.update(1L, updateDto);
		});

		verify(userRepository, never()).save(any());
	}

	@Test
	void testUpdate_WhenPasswordIsBlank_ShouldNotUpdatePassword() {
		UserDto updateDto = new UserDto();
		updateDto.setUsername("testuser");
		updateDto.setPassword("");

		when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
		when(userRepository.save(any(User.class))).thenReturn(testUser);

		userService.update(1L, updateDto);

		verify(passwordEncoder, never()).encode(anyString());
	}

	@Test
	void testDelete_ShouldDeleteUser() {
		doNothing().when(userRepository).deleteById(1L);

		userService.delete(1L);

		verify(userRepository, times(1)).deleteById(1L);
	}

	@Test
	void testFindByUsername_WhenUserExists_ShouldReturnUser() {
		when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

		Optional<User> result = userService.findByUsername("testuser");

		assertTrue(result.isPresent());
		assertEquals(testUser, result.get());
		verify(userRepository, times(1)).findByUsername("testuser");
	}

	@Test
	void testFindByUsername_WhenUserNotExists_ShouldReturnEmpty() {
		when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

		Optional<User> result = userService.findByUsername("nonexistent");

		assertFalse(result.isPresent());
		verify(userRepository, times(1)).findByUsername("nonexistent");
	}

	@Test
	void testExistsByUsername_WhenUserExists_ShouldReturnTrue() {
		when(userRepository.existsByUsername("testuser")).thenReturn(true);

		boolean result = userService.existsByUsername("testuser");

		assertTrue(result);
		verify(userRepository, times(1)).existsByUsername("testuser");
	}

	@Test
	void testExistsByUsername_WhenUserNotExists_ShouldReturnFalse() {
		when(userRepository.existsByUsername("nonexistent")).thenReturn(false);

		boolean result = userService.existsByUsername("nonexistent");

		assertFalse(result);
		verify(userRepository, times(1)).existsByUsername("nonexistent");
	}
}

