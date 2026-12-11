package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;

public record SkillDto(
				@NotBlank(message = "{validation.summary.required}")
				String summary,
				@NotBlank(message = "{validation.details.required}")
				String details) {
}
