package com.felixsiu.resume.model.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 以 Validator 直接測 ProjectDto 上不重複的 HTTP(S) URL {@code @Pattern}（代表欄位 liveUrl）。
 * slug 與 identifier regex 相同，由 RegisterDtoValidationTest 覆蓋，此處不重複測。
 * Locale 固定 zh-HK，對齊 {@code ValidationMessages_zh_HK}。
 */
class ProjectDtoValidationTest {

		private static final String URL_MESSAGE = "請輸入有效的網址（必須以 http:// 或 https:// 開頭）";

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
		void liveUrl_missingScheme_failsUrlPattern() {
				ProjectDto dto = projectWithLiveUrl("example.com/path");

				Set<ConstraintViolation<ProjectDto>> violations = validator.validate(dto);

				assertThat(violations).anySatisfy(v -> {
						assertThat(v.getPropertyPath().toString()).isEqualTo("liveUrl");
						assertThat(v.getMessage()).isEqualTo(URL_MESSAGE);
				});
		}

		@Test
		void liveUrl_nonHttpScheme_failsUrlPattern() {
				ProjectDto dto = projectWithLiveUrl("ftp://example.com/path");

				Set<ConstraintViolation<ProjectDto>> violations = validator.validate(dto);

				assertThat(violations).anySatisfy(v -> {
						assertThat(v.getPropertyPath().toString()).isEqualTo("liveUrl");
						assertThat(v.getMessage()).isEqualTo(URL_MESSAGE);
				});
		}

		@Test
		void liveUrl_validHttps_hasNoUrlViolations() {
				ProjectDto dto = projectWithLiveUrl("https://example.com/path");

				assertThat(validator.validate(dto))
								.noneMatch(v -> "liveUrl".equals(v.getPropertyPath().toString()));
		}

		@Test
		void liveUrl_null_skipsPattern() {
				ProjectDto dto = projectWithLiveUrl(null);

				assertThat(validator.validate(dto))
								.noneMatch(v -> "liveUrl".equals(v.getPropertyPath().toString()));
		}

		private static ProjectDto projectWithLiveUrl(String liveUrl) {
				return new ProjectDto(
								"my-project",
								"My Project", null, null,
								"value", null, null,
								"summary", null, null,
								false,
								List.of(new ProjectStackDto("Java")),
								null, null, null,
								null, null, null,
								null, null, null,
								null, null, null,
								null, null, null,
								liveUrl,
								null
				);
		}
}
