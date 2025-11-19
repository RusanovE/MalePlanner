package org.example.maleplanner.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDto {

	private Long id;

	@NotBlank
	@Size(min = 3, max = 100)
	private String username;

	@NotBlank
	@Size(min = 6, max = 100)
	private String password;

	// Optional; defaults to USER when registering
	private String role;

	private Boolean enabled;
}



