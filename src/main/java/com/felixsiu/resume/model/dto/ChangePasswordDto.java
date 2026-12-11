package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordDto(
				@NotBlank(message = "{validation.oldPassword.required}") String oldPassword,
				@NotBlank(message = "{validation.newPassword.required}")
				@Size(min = 8, max = 20, message = "{validation.password.size}")
				@Pattern(
								regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]+$",
								message = "{validation.password.pattern}"
				)
				String newPassword
) {
}
