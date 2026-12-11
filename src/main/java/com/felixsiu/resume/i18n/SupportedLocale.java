package com.felixsiu.resume.i18n;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * 全站支援的語系：{@code en}、{@code zh-HK}、{@code zh-CN}。
 * 供 {@code AppLocaleResolver} 解析 {@code ?lang=} 與 {@code Accept-Language}。
 */
public final class SupportedLocale {
		
		public static final Locale EN = Locale.forLanguageTag("en");
		public static final Locale ZH_HK = Locale.forLanguageTag("zh-HK");
		public static final Locale ZH_CN = Locale.forLanguageTag("zh-CN");
		
		/**
		 * 請求未指定語系時的預設。
		 */
		public static final Locale DEFAULT = EN;
		
		private static final List<Locale> ALL = List.of(EN, ZH_HK, ZH_CN);
		
		private SupportedLocale() {
		}
		
		public static List<Locale> all() {
				return ALL;
		}
		
		/**
		 * 解析 {@code ?lang=} 參數。不支援或空白時回傳 empty（視為未指定）。
		 * 接受 {@code en}、{@code zh-HK}/{@code zh_HK}、{@code zh-CN}/{@code zh_CN}（大小寫不敏感）。
		 */
		public static Optional<Locale> fromLangParam(String raw) {
				if (raw == null) {
						return Optional.empty();
				}
				String normalized = raw.trim().replace('_', '-').toLowerCase(Locale.ROOT);
				if (normalized.isEmpty()) {
						return Optional.empty();
				}
				return switch (normalized) {
						case "en" -> Optional.of(EN);
						case "zh-hk" -> Optional.of(ZH_HK);
						case "zh-cn" -> Optional.of(ZH_CN);
						default -> Optional.empty();
				};
		}
		
		/**
		 * 將 {@code Accept-Language} 候選對應到支援語系。
		 * 精確 language tag 優先；{@code en} 只看 language；{@code zh} 需帶 region {@code HK}/{@code CN}。
		 * 純 {@code zh}（無 region）不匹配，避免默默選錯。
		 */
		public static Optional<Locale> match(Locale requested) {
				if (requested == null) {
						return Optional.empty();
				}
				
				String tag = requested.toLanguageTag();
				for (Locale supported : ALL) {
						if (supported.toLanguageTag().equalsIgnoreCase(tag)) {
								return Optional.of(supported);
						}
				}
				
				String language = requested.getLanguage();
				if (language == null || language.isEmpty()) {
						return Optional.empty();
				}
				
				if ("en".equalsIgnoreCase(language)) {
						return Optional.of(EN);
				}
				
				if ("zh".equalsIgnoreCase(language)) {
						String region = requested.getCountry();
						if ("HK".equalsIgnoreCase(region)) {
								return Optional.of(ZH_HK);
						}
						if ("CN".equalsIgnoreCase(region)) {
								return Optional.of(ZH_CN);
						}
				}
				
				return Optional.empty();
		}
}
