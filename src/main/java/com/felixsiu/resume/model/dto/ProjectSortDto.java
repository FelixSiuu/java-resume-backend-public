package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ProjectSortDto(
				@NotEmpty(message = "{validation.slugs.required}")
				List<@NotBlank(message = "{validation.slug.required}") String> slugs
) {
}
