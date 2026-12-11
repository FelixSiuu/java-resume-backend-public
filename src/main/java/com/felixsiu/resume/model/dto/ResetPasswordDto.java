package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordDto(
				@NotBlank(message = "{validation.token.required}")
				String token,
				@NotBlank(message = "{validation.password.required}")
				@Size(min = 8, max = 20, message = "{validation.password.size}")
				@Pattern(
								regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]+$",
								message = "{validation.password.pattern}"
				)
				String password
) {
}
