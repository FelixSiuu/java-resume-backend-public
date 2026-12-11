package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;

public record ProjectStackDto(
				@NotBlank(message = "{validation.stack.required}")
				String stackName
) {
}
