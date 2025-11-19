package org.example.maleplanner.controller;

import jakarta.validation.Valid;
import org.example.maleplanner.dto.UserDto;
import org.example.maleplanner.entity.User;
import org.example.maleplanner.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

	private final UserService userService;

	public AuthController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@GetMapping("/register")
	public String registerForm(Model model) {
		model.addAttribute("user", new UserDto());
		return "register";
	}

	@PostMapping("/register")
	public String register(@Valid @ModelAttribute("user") UserDto userDto, BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			return "register";
		}
		if (userService.existsByUsername(userDto.getUsername())) {
			bindingResult.rejectValue("username", "exists", "Користувач з таким логіном вже існує");
			return "register";
		}
		userDto.setRole("USER");
		userDto.setEnabled(true);
		User user = userService.create(userDto);
		if (user.getId() == null) {
			bindingResult.reject("error", "Не вдалося створити користувача");
			return "register";
		}
		return "redirect:/login?registered";
	}
}



