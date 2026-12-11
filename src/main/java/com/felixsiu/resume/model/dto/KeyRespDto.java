package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record KeyRespDto(
				@NotNull(message = "{validation.workingId.required}")
				Integer workingId,
				String title,
				@NotBlank(message = "{validation.responsibility.required}")
				String responsibility
) {
}
