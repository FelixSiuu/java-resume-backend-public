package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordDto(
				@NotBlank(message = "{validation.email.required}")
				@Email(message = "{validation.email.invalid}")
				String email,
				@NotBlank(message = "{validation.captcha.required}")
				String captcha
) {
}
