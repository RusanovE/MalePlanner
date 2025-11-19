package org.example.maleplanner.controller;

import jakarta.validation.Valid;
import org.example.maleplanner.dto.UserDto;
import org.example.maleplanner.entity.User;
import org.example.maleplanner.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

	private final UserService userService;

	public AdminUserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping
	public String list(Model model) {
		model.addAttribute("users", userService.getAll());
		return "admin/users";
	}

	@GetMapping("/new")
	public String createForm(Model model) {
		UserDto dto = new UserDto();
		dto.setEnabled(true);
		dto.setRole("USER");
		model.addAttribute("user", dto);
		model.addAttribute("isCreate", true);
		return "admin/user_form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("user") UserDto userDto, BindingResult bindingResult, Model model) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("isCreate", true);
			return "admin/user_form";
		}
		if (userService.existsByUsername(userDto.getUsername())) {
			bindingResult.rejectValue("username", "exists", "Користувач з таким логіном вже існує");
			model.addAttribute("isCreate", true);
			return "admin/user_form";
		}
		if (userDto.getRole() == null || userDto.getRole().isBlank()) {
			userDto.setRole("USER");
		}
		if (userDto.getEnabled() == null) {
			userDto.setEnabled(true);
		}
		userService.create(userDto);
		return "redirect:/admin/users";
	}

	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable Long id, Model model) {
		Optional<User> userOpt = userService.getById(id);
		User user = userOpt.orElseThrow(() -> new IllegalArgumentException("User not found"));
		UserDto dto = new UserDto();
		dto.setId(user.getId());
		dto.setUsername(user.getUsername());
		dto.setRole(user.getRole());
		dto.setEnabled(user.isEnabled());
		model.addAttribute("user", dto);
		model.addAttribute("isCreate", false);
		return "admin/user_form";
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @Valid @ModelAttribute("user") UserDto userDto, BindingResult bindingResult, Model model) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("isCreate", false);
			return "admin/user_form";
		}
		userService.update(id, userDto);
		return "redirect:/admin/users";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id) {
		userService.delete(id);
		return "redirect:/admin/users";
	}
}



