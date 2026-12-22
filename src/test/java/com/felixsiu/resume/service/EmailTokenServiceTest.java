package com.felixsiu.resume.service;

import com.felixsiu.resume.config.MailProperties;
import com.felixsiu.resume.i18n.LocaleMessageResolver;
import com.felixsiu.resume.i18n.SupportedLocale;
import com.felixsiu.resume.model.EmailTokenMap;
import com.felixsiu.resume.service.emailtoken.EmailTokenBaseService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Locale;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailTokenServiceTest {
		
		@Mock
		private EmailTokenBaseService emailTokenBaseService;
		@Mock
		private MailProperties mailProperties;
		@Mock
		private JavaMailSender javaMailSender;
		@Mock
		private LocaleMessageResolver localeMessageResolver;
		@InjectMocks
		private EmailTokenService emailTokenService;
		
		@BeforeEach
		void setUpMail() {
				when(emailTokenBaseService.revokeUnusedByUserId(anyString(), anyString())).thenReturn(0);
				when(emailTokenBaseService.insert(anyString(), anyString(), anyString(), anyString())).thenReturn(true);
				when(mailProperties.getFrom()).thenReturn("noreply@example.com");
				lenient().when(mailProperties.getFrontendBaseUrl()).thenReturn("http://localhost:5173");
		}
		
		@AfterEach
		void clearLocale() {
				LocaleContextHolder.resetLocaleContext();
		}
		
		static Stream<Arguments> locales() {
				return Stream.of(
								Arguments.of(SupportedLocale.EN, "en"),
								Arguments.of(SupportedLocale.ZH_HK, "zh-HK"),
								Arguments.of(SupportedLocale.ZH_CN, "zh-CN")
				);
		}
		
		@ParameterizedTest
		@MethodSource("locales")
		void sendVerifyEmail_usesLocaleSubjectBodyAndPrefixedLink(Locale locale, String localeTag) {
				LocaleContextHolder.setLocale(locale);
				when(localeMessageResolver.resolve("MAIL_VERIFY_SUBJECT")).thenReturn("subject-" + localeTag);
				when(localeMessageResolver.resolve(eq("MAIL_VERIFY_BODY"), any(Object[].class)))
								.thenAnswer(invocation -> bodyFromArgs(invocation.getArgument(1)));
				
				emailTokenService.sendVerifyTokenEmail("felix@example.com", "uuid-123", EmailTokenMap.VERIFY);
				
				SimpleMailMessage sent = captureSentMail();
				assertThat(sent.getSubject()).isEqualTo("subject-" + localeTag);
				assertThat(sent.getText()).contains("http://localhost:5173/" + localeTag + "/verify-email?token=");
				assertThat(sent.getText()).doesNotContain("/reset-password");
		}
		
		@ParameterizedTest
		@MethodSource("locales")
		void sendResetEmail_usesLocaleSubjectBodyAndPrefixedLink(Locale locale, String localeTag) {
				LocaleContextHolder.setLocale(locale);
				when(localeMessageResolver.resolve("MAIL_RESET_SUBJECT")).thenReturn("subject-" + localeTag);
				when(localeMessageResolver.resolve(eq("MAIL_RESET_BODY"), any(Object[].class)))
								.thenAnswer(invocation -> bodyFromArgs(invocation.getArgument(1)));
				
				emailTokenService.sendVerifyTokenEmail("felix@example.com", "uuid-123", EmailTokenMap.RESET);
				
				SimpleMailMessage sent = captureSentMail();
				assertThat(sent.getSubject()).isEqualTo("subject-" + localeTag);
				assertThat(sent.getText()).contains("http://localhost:5173/" + localeTag + "/reset-password?token=");
				assertThat(sent.getText()).doesNotContain("/verify-email");
		}
		
		@ParameterizedTest
		@MethodSource("locales")
		void sendDeleteEmail_usesLocaleSubjectAndCodeWithoutLink(Locale locale, String localeTag) {
				LocaleContextHolder.setLocale(locale);
				when(localeMessageResolver.resolve("MAIL_DELETE_SUBJECT")).thenReturn("subject-" + localeTag);
				when(localeMessageResolver.resolve(eq("MAIL_DELETE_BODY"), any(Object[].class)))
								.thenAnswer(invocation -> {
										Object[] args = invocation.getArgument(1);
										return "code=" + args[0] + "; minutes=" + args[1];
								});
				
				emailTokenService.sendVerifyTokenEmail("felix@example.com", "uuid-123", EmailTokenMap.DELETE);
				
				SimpleMailMessage sent = captureSentMail();
				assertThat(sent.getSubject()).isEqualTo("subject-" + localeTag);
				assertThat(sent.getText()).contains("code=");
				assertThat(sent.getText()).doesNotContain("http://");
				assertThat(sent.getText()).doesNotContain("verify-email");
				assertThat(sent.getText()).doesNotContain("reset-password");
				assertThat(sent.getText()).doesNotContain("token=");
		}
		
		@Test
		void sendVerifyEmail_stripsTrailingSlashFromFrontendBaseUrl() {
				LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
				when(mailProperties.getFrontendBaseUrl()).thenReturn("http://localhost:5173/");
				when(localeMessageResolver.resolve("MAIL_VERIFY_SUBJECT")).thenReturn("電子郵箱驗證");
				when(localeMessageResolver.resolve(eq("MAIL_VERIFY_BODY"), any(Object[].class)))
								.thenAnswer(invocation -> bodyFromArgs(invocation.getArgument(1)));
				
				emailTokenService.sendVerifyTokenEmail("felix@example.com", "uuid-123", EmailTokenMap.VERIFY);
				
				SimpleMailMessage sent = captureSentMail();
				assertThat(sent.getText()).contains("http://localhost:5173/zh-HK/verify-email?token=");
				assertThat(sent.getText()).doesNotContain("http://localhost:5173//zh-HK");
		}
		
		private SimpleMailMessage captureSentMail() {
				ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
				verify(javaMailSender).send(captor.capture());
				return captor.getValue();
		}
		
		private static String bodyFromArgs(Object[] args) {
				return "link=" + args[0] + "; minutes=" + args[1];
		}
}
