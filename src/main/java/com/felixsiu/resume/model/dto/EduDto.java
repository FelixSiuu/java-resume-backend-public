package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;

public record EduDto(
				@NotBlank(message = "{validation.startDate.required}")
				String startDate,
				@NotBlank(message = "{validation.endDate.required}")
				String endDate,
				@NotBlank(message = "{validation.institution.required}")
				String institution,
				String degree,
				@NotBlank(message = "{validation.major.required}")
				String major,
				@NotBlank(message = "{validation.location.required}")
				String location
) {
}
