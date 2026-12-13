package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;

public record EduDto(
				@NotBlank(message = "{validation.startDate.required}")
				String startDate,
				@NotBlank(message = "{validation.endDate.required}")
				String endDate,
				@NotBlank(message = "{validation.institution.required}")
				String institution,
				String institutionZhHk,
				String institutionZhCn,
				String degree,
				String degreeZhHk,
				String degreeZhCn,
				@NotBlank(message = "{validation.major.required}")
				String major,
				String majorZhHk,
				String majorZhCn,
				@NotBlank(message = "{validation.location.required}")
				String location,
				String locationZhHk,
				String locationZhCn
) {
}
