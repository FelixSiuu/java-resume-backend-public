package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record WorkingExpDto(
				@NotBlank(message = "{validation.startDate.required}")
				String startDate,
				String endDate,
				@NotBlank(message = "{validation.jobTitle.required}")
				String jobTitle,
				@NotBlank(message = "{validation.company.required}")
				String company,
				@NotBlank(message = "{validation.location.required}")
				String location,
				List<KeyRespDto> keyResponsibilities
) {
}
