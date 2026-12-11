package com.felixsiu.resume.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class AppLocaleResolverTest {

		private AppLocaleResolver resolver;

		@BeforeEach
		void setUp() {
				resolver = new AppLocaleResolver();
		}

		@Test
		void langParam_overridesAcceptLanguage() {
				MockHttpServletRequest request = new MockHttpServletRequest();
				request.setParameter("lang", "zh-HK");
				request.addHeader("Accept-Language", "en");

				assertThat(resolver.resolveLocale(request).toLanguageTag()).isEqualTo("zh-HK");
		}

		@Test
		void acceptLanguage_usedWhenNoLangParam() {
				MockHttpServletRequest request = new MockHttpServletRequest();
				request.addHeader("Accept-Language", "zh-CN");

				assertThat(resolver.resolveLocale(request).toLanguageTag()).isEqualTo("zh-CN");
		}

		@Test
		void defaultsToEn_whenNeitherProvided() {
				MockHttpServletRequest request = new MockHttpServletRequest();

				assertThat(resolver.resolveLocale(request).toLanguageTag()).isEqualTo("en");
		}

		@Test
		void unsupportedLangParam_fallsBackToAcceptLanguage() {
				MockHttpServletRequest request = new MockHttpServletRequest();
				request.setParameter("lang", "fr");
				request.addHeader("Accept-Language", "zh-HK");

				assertThat(resolver.resolveLocale(request).toLanguageTag()).isEqualTo("zh-HK");
		}

		@Test
		void unsupportedLangParam_andNoHeader_defaultsToEn() {
				MockHttpServletRequest request = new MockHttpServletRequest();
				request.setParameter("lang", "fr");

				assertThat(resolver.resolveLocale(request).toLanguageTag()).isEqualTo("en");
		}

		@Test
		void acceptLanguage_skipsUnsupportedAndPicksNext() {
				MockHttpServletRequest request = new MockHttpServletRequest();
				request.addHeader("Accept-Language", "fr,zh-CN;q=0.8");

				assertThat(resolver.resolveLocale(request).toLanguageTag()).isEqualTo("zh-CN");
		}

		@Test
		void acceptLanguage_respectsQValueOrder() {
				MockHttpServletRequest request = new MockHttpServletRequest();
				request.addHeader("Accept-Language", "zh-HK;q=0.5, zh-CN;q=0.9");

				assertThat(resolver.resolveLocale(request).toLanguageTag()).isEqualTo("zh-CN");
		}

		@Test
		void blankAcceptLanguage_defaultsToEn() {
				MockHttpServletRequest request = new MockHttpServletRequest();
				request.addHeader("Accept-Language", "   ");

				assertThat(resolver.resolveLocale(request).toLanguageTag()).isEqualTo("en");
		}

		@Test
		void unsupportedAcceptLanguageOnly_defaultsToEn() {
				MockHttpServletRequest request = new MockHttpServletRequest();
				request.addHeader("Accept-Language", "ja,fr;q=0.8");

				assertThat(resolver.resolveLocale(request).toLanguageTag()).isEqualTo("en");
		}

		@Test
		void langParam_normalizesUnderscoreAndCase() {
				MockHttpServletRequest request = new MockHttpServletRequest();
				request.setParameter("lang", "zh_hk");

				assertThat(resolver.resolveLocale(request).toLanguageTag()).isEqualTo("zh-HK");
		}
}
