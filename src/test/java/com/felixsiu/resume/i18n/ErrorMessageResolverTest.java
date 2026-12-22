package com.felixsiu.resume.i18n;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ErrorMessageResolverTest {
		
		private static final String CODE = "USERNAME_TAKEN";
		
		@Mock
		private LocaleMessageResolver localeMessageResolver;
		
		@InjectMocks
		private ErrorMessageResolver resolver;
		
		@Test
		void resolve_delegatesToLocaleMessageResolver() {
				when(localeMessageResolver.resolve(CODE)).thenReturn("User already exists");
				
				assertThat(resolver.resolve(CODE)).isEqualTo("User already exists");
				verify(localeMessageResolver).resolve(CODE);
		}
		
		@Test
		void resolve_withArgs_delegatesToLocaleMessageResolver() {
				Object[] args = {"alice"};
				when(localeMessageResolver.resolve(CODE, args)).thenReturn("User alice already exists");
				
				assertThat(resolver.resolve(CODE, args)).isEqualTo("User alice already exists");
				verify(localeMessageResolver).resolve(CODE, args);
		}
}
