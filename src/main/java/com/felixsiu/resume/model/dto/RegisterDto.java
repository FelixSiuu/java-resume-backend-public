package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterDto(
				@NotBlank(message = "{validation.username.required}")
				@Size(min = 3, max = 20, message = "{validation.username.size}")
				@Pattern(
								regexp = "^[a-zA-Z0-9_-]+$",
								message = "{validation.username.pattern}"
				)
				String username,
				@NotBlank(message = "{validation.password.required}")
				@Size(min = 8, max = 20, message = "{validation.password.size}")
				@Pattern(
								regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]+$",
								message = "{validation.password.pattern}"
				)
				String password,
				@NotBlank(message = "{validation.email.required}")
				@Email(message = "{validation.email.invalid}")
				String email
) {
}
