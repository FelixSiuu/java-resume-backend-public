package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailDto(
				@NotBlank(message = "{validation.email.required}")
				@Email(message = "{validation.email.invalid}")
				String email
) {
}
