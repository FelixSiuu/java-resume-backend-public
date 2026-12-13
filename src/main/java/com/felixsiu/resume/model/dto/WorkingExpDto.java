package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record WorkingExpDto(
				@NotBlank(message = "{validation.startDate.required}")
				String startDate,
				String endDate,
				@NotBlank(message = "{validation.jobTitle.required}")
				String jobTitle,
				String jobTitleZhHk,
				String jobTitleZhCn,
				@NotBlank(message = "{validation.company.required}")
				String company,
				String companyZhHk,
				String companyZhCn,
				@NotBlank(message = "{validation.location.required}")
				String location,
				String locationZhHk,
				String locationZhCn,
				List<KeyRespDto> keyResponsibilities
) {
}
