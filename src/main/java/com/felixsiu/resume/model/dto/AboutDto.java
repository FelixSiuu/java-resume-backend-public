package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;

public record AboutDto(
				@NotBlank(message = "{validation.paragraph.required}")
				String paragraph,
				String paragraphZhHk,
				String paragraphZhCn) {
}
