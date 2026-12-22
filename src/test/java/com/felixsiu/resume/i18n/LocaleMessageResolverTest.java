package com.felixsiu.resume.i18n;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocaleMessageResolverTest {
		
		private static final String KEY = "USERNAME_TAKEN";
		
		@Mock
		private MessageSource messageSource;
		
		@InjectMocks
		private LocaleMessageResolver resolver;
		
		@AfterEach
		void clearLocale() {
				LocaleContextHolder.resetLocaleContext();
		}
		
		@Test
		void resolve_zhHk_returnsTraditionalChinese() {
				LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
				when(messageSource.getMessage(eq(KEY), isNull(), isNull(), eq(SupportedLocale.ZH_HK)))
								.thenReturn("該用戶已存在");
				
				assertThat(resolver.resolve(KEY)).isEqualTo("該用戶已存在");
		}
		
		@Test
		void resolve_en_returnsEnglish() {
				LocaleContextHolder.setLocale(SupportedLocale.EN);
				when(messageSource.getMessage(eq(KEY), isNull(), isNull(), eq(SupportedLocale.EN)))
								.thenReturn("User already exists");
				
				assertThat(resolver.resolve(KEY)).isEqualTo("User already exists");
		}
		
		@Test
		void resolve_zhCn_returnsSimplifiedChinese() {
				LocaleContextHolder.setLocale(SupportedLocale.ZH_CN);
				when(messageSource.getMessage(eq(KEY), isNull(), isNull(), eq(SupportedLocale.ZH_CN)))
								.thenReturn("该用户已存在");
				
				assertThat(resolver.resolve(KEY)).isEqualTo("该用户已存在");
		}
		
		@Test
		void resolve_missingInRequestLocale_fallsBackToEn() {
				LocaleContextHolder.setLocale(SupportedLocale.ZH_CN);
				when(messageSource.getMessage(eq(KEY), isNull(), isNull(), eq(SupportedLocale.ZH_CN)))
								.thenReturn(null);
				when(messageSource.getMessage(eq(KEY), isNull(), isNull(), eq(SupportedLocale.EN)))
								.thenReturn("User already exists");
				
				assertThat(resolver.resolve(KEY)).isEqualTo("User already exists");
		}
		
		@Test
		void resolve_missingInEn_fallsBackToZhHk() {
				LocaleContextHolder.setLocale(SupportedLocale.EN);
				when(messageSource.getMessage(eq(KEY), isNull(), isNull(), eq(SupportedLocale.EN)))
								.thenReturn(null);
				when(messageSource.getMessage(eq(KEY), isNull(), isNull(), eq(SupportedLocale.ZH_HK)))
								.thenReturn("該用戶已存在");
				
				assertThat(resolver.resolve(KEY)).isEqualTo("該用戶已存在");
		}
		
		@Test
		void resolve_missingInZhCnAndEn_fallsBackToZhHk() {
				LocaleContextHolder.setLocale(SupportedLocale.ZH_CN);
				when(messageSource.getMessage(eq(KEY), isNull(), isNull(), eq(SupportedLocale.ZH_CN)))
								.thenReturn(null);
				when(messageSource.getMessage(eq(KEY), isNull(), isNull(), eq(SupportedLocale.EN)))
								.thenReturn(null);
				when(messageSource.getMessage(eq(KEY), isNull(), isNull(), eq(SupportedLocale.ZH_HK)))
								.thenReturn("該用戶已存在");
				
				assertThat(resolver.resolve(KEY)).isEqualTo("該用戶已存在");
		}
		
		@Test
		void resolve_missingInAllLocales_returnsKey() {
				LocaleContextHolder.setLocale(SupportedLocale.ZH_CN);
				when(messageSource.getMessage(eq("UNKNOWN_KEY"), isNull(), isNull(), any()))
								.thenReturn(null);
				
				assertThatCode(() -> resolver.resolve("UNKNOWN_KEY"))
								.doesNotThrowAnyException();
				assertThat(resolver.resolve("UNKNOWN_KEY")).isEqualTo("UNKNOWN_KEY");
		}
		
		@Test
		void resolve_withArgs_passesArgsToMessageSource() {
				LocaleContextHolder.setLocale(SupportedLocale.EN);
				Object[] args = {"alice"};
				when(messageSource.getMessage(eq(KEY), eq(args), isNull(), eq(SupportedLocale.EN)))
								.thenReturn("User alice already exists");
				
				assertThat(resolver.resolve(KEY, args)).isEqualTo("User alice already exists");
		}
}
