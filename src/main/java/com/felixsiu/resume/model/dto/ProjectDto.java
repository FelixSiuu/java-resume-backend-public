package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record ProjectDto(
				@NotBlank(message = "{validation.slug.required}")
				@Pattern(
								regexp = "^[a-zA-Z0-9_-]+$",
								message = "{validation.slug.pattern}"
				)
				String slug,
				@NotBlank(message = "{validation.project.name.required}")
				String name,
				@NotBlank(message = "{validation.project.value.required}")
				String value,
				@NotBlank(message = "{validation.summary.required}")
				String summary,
				@NotNull(message = "{validation.featured.required}")
				Boolean featured,
				@NotNull(message = "{validation.stacks.required}")
				List<ProjectStackDto> stacks,
				String role,
				String duration,
				String challenge,
				String solution,
				String impact,
				@Pattern(
								regexp = "^https?://[\\w.-]+(?:\\.[\\w.-]+)+[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=]*$",
								message = "{validation.url.invalid}"
				)
				String liveUrl,
				@Pattern(
								regexp = "^https?://[\\w.-]+(?:\\.[\\w.-]+)+[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=]*$",
								message = "{validation.url.invalid}"
				)
				String repoUrl
) {
}
