package com.felixsiu.resume.model.dto;

import com.felixsiu.resume.validator.ValidSocialLinks;
import jakarta.validation.constraints.Email;
import lombok.Data;

import java.util.Map;

@Data
public class ContactDto {
		private String displayName;
		private String title;
		private String titleZhHk;
		private String titleZhCn;
		@Email(message = "{validation.email.invalid}")
		private String email;
		private String phone;
		private String address;
		private String addressZhHk;
		private String addressZhCn;
		@ValidSocialLinks
		private Map<String, String> socialLinks;
		private Map<String, Boolean> publicMap;
		
}
