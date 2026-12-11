package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;

public record ValidateEmailTokenDto(
				@NotBlank(message = "{validation.token.required}")
				String token
) {
}
