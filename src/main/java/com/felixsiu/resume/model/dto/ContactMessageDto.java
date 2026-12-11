package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactMessageDto(
				@NotBlank(message = "{validation.name.required}")
				@Size(max = 80, message = "{validation.name.size}")
				String name,
				@NotBlank(message = "{validation.email.required}")
				@Email(message = "{validation.email.invalid}")
				String email,
				@Size(max = 120, message = "{validation.subject.size}")
				String subject,
				@NotBlank(message = "{validation.message.required}")
				@Size(min = 10, max = 2000, message = "{validation.message.size}")
				String message,
				String website
) {
}
