package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginDto(
				@NotBlank(message = "{validation.username.required}")
				@Size(min = 3, max = 20, message = "{validation.username.size}")
				@Pattern(
								regexp = "^[a-zA-Z0-9_-]+$",
								message = "{validation.username.pattern}"
				)
				String username,
				@NotBlank(message = "{validation.password.required}")
				@Size(min = 6, max = 50, message = "{validation.password.size}")
				String password,
				@NotBlank(message = "{validation.captcha.required}")
				String captcha,
				Boolean rememberMe
) {
		public LoginDto{
				if(rememberMe == null) rememberMe = false;
		}
}
