package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;

public record SkillDto(
				@NotBlank(message = "{validation.summary.required}")
				String summary,
				String summaryZhHk,
				String summaryZhCn,
				@NotBlank(message = "{validation.details.required}")
				String details,
				String detailsZhHk,
				String detailsZhCn) {
}
