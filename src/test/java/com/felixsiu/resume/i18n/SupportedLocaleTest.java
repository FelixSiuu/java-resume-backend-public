package com.felixsiu.resume.i18n;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class SupportedLocaleTest {

		@Test
		void defaultLocale_isEn() {
				assertThat(SupportedLocale.DEFAULT.toLanguageTag()).isEqualTo("en");
		}

		@Test
		void all_containsOnlySupportedLocales() {
				assertThat(SupportedLocale.all())
								.extracting(Locale::toLanguageTag)
								.containsExactly("en", "zh-HK", "zh-CN");
		}

		@ParameterizedTest
		@CsvSource({
						"en, en",
						"EN, en",
						"zh-HK, zh-HK",
						"zh_HK, zh-HK",
						"zh-hk, zh-HK",
						"zh-CN, zh-CN",
						"zh_CN, zh-CN",
						"zh-cn, zh-CN",
						"  zh-HK  , zh-HK"
		})
		void fromLangParam_supportedValues(String raw, String expectedTag) {
				assertThat(SupportedLocale.fromLangParam(raw))
								.hasValueSatisfying(locale ->
												assertThat(locale.toLanguageTag()).isEqualTo(expectedTag));
		}

		@ParameterizedTest
		@NullAndEmptySource
		@ValueSource(strings = {" ", "fr", "zh", "zh-TW", "ja"})
		void fromLangParam_unsupportedOrBlank_returnsEmpty(String raw) {
				assertThat(SupportedLocale.fromLangParam(raw)).isEmpty();
		}

		@Test
		void match_exactLanguageTags() {
				assertThat(SupportedLocale.match(Locale.forLanguageTag("en"))).contains(SupportedLocale.EN);
				assertThat(SupportedLocale.match(Locale.forLanguageTag("zh-HK"))).contains(SupportedLocale.ZH_HK);
				assertThat(SupportedLocale.match(Locale.forLanguageTag("zh-CN"))).contains(SupportedLocale.ZH_CN);
		}

		@Test
		void match_englishLanguageOnly() {
				assertThat(SupportedLocale.match(Locale.US)).contains(SupportedLocale.EN);
				assertThat(SupportedLocale.match(Locale.UK)).contains(SupportedLocale.EN);
		}

		@Test
		void match_chineseRequiresRegion() {
				assertThat(SupportedLocale.match(Locale.forLanguageTag("zh-HK"))).contains(SupportedLocale.ZH_HK);
				assertThat(SupportedLocale.match(Locale.forLanguageTag("zh-CN"))).contains(SupportedLocale.ZH_CN);
				assertThat(SupportedLocale.match(Locale.forLanguageTag("zh"))).isEmpty();
				assertThat(SupportedLocale.match(Locale.forLanguageTag("zh-TW"))).isEmpty();
		}

		@Test
		void match_unsupportedOrNull_returnsEmpty() {
				assertThat(SupportedLocale.match(null)).isEmpty();
				assertThat(SupportedLocale.match(Locale.FRENCH)).isEmpty();
				assertThat(SupportedLocale.match(Locale.JAPANESE)).isEmpty();
		}
}
