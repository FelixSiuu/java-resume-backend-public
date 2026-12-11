package com.felixsiu.resume.model.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 以 Validator 直接測 RegisterDto 上兩組不重複的 {@code @Pattern}（identifier / password）。
 * 不經 Spring MVC。Locale 固定 zh-HK，對齊 {@code ValidationMessages_zh_HK}。
 */
class RegisterDtoValidationTest {

		private static ValidatorFactory factory;
		private static Validator validator;
		private static Locale previousLocale;

		@BeforeAll
		static void setUpValidator() {
				previousLocale = Locale.getDefault();
				Locale.setDefault(Locale.forLanguageTag("zh-HK"));
				factory = Validation.buildDefaultValidatorFactory();
				validator = factory.getValidator();
		}

		@AfterAll
		static void tearDown() {
				factory.close();
				Locale.setDefault(previousLocale);
		}

		@Test
		void username_withIllegalChar_failsIdentifierPattern() {
				RegisterDto dto = new RegisterDto("felix!", "Password1", "a@b.com");

				Set<ConstraintViolation<RegisterDto>> violations = validator.validate(dto);

				assertThat(violations).anySatisfy(v -> {
						assertThat(v.getPropertyPath().toString()).isEqualTo("username");
						assertThat(v.getMessage()).isEqualTo("username 只能包含英文字母、數字、底線或連字號");
				});
		}

		@Test
		void password_lettersOnly_failsPasswordPattern() {
				RegisterDto dto = new RegisterDto("felix", "PasswordOnly", "a@b.com");

				Set<ConstraintViolation<RegisterDto>> violations = validator.validate(dto);

				assertThat(violations).anySatisfy(v -> {
						assertThat(v.getPropertyPath().toString()).isEqualTo("password");
						assertThat(v.getMessage()).isEqualTo("密碼必須同時包含字母和數字");
				});
		}

		@Test
		void password_digitsOnly_failsPasswordPattern() {
				RegisterDto dto = new RegisterDto("felix", "12345678", "a@b.com");

				Set<ConstraintViolation<RegisterDto>> violations = validator.validate(dto);

				assertThat(violations)
								.extracting(ConstraintViolation::getMessage)
								.contains("密碼必須同時包含字母和數字");
		}

		@Test
		void password_withSpecialChar_failsPasswordPattern() {
				RegisterDto dto = new RegisterDto("felix", "Pass@123", "a@b.com");

				Set<ConstraintViolation<RegisterDto>> violations = validator.validate(dto);

				assertThat(violations).anySatisfy(v -> {
						assertThat(v.getPropertyPath().toString()).isEqualTo("password");
						assertThat(v.getMessage()).isEqualTo("密碼必須同時包含字母和數字");
				});
		}

		@Test
		void validDto_hasNoViolations() {
				RegisterDto dto = new RegisterDto("felix", "Password1", "a@b.com");

				assertThat(validator.validate(dto)).isEmpty();
		}
}
