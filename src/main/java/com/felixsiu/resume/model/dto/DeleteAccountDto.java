package com.felixsiu.resume.model.dto;

import jakarta.validation.constraints.NotBlank;

public record DeleteAccountDto(
				@NotBlank(message = "{validation.verificationCode.required}")
				String code
) {
}
