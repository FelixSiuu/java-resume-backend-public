package com.felixsiu.resume.config;

import com.felixsiu.resume.i18n.SupportedLocale;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Enumeration;
import java.util.Locale;
import java.util.Optional;

/**
 * 全站 Locale 解析：{@code ?lang=} &gt; {@code Accept-Language} &gt; 預設 {@code en}。
 * <p>
 * 由 {@code DispatcherServlet} 在 handler interceptor 之前寫入 {@code LocaleContextHolder}，
 * Auth／XSRF 攔截器失敗路徑也能讀到同一語系。
 */
public class AppLocaleResolver implements LocaleResolver {

		public static final String LANG_PARAM = "lang";

		@Override
		public Locale resolveLocale(HttpServletRequest request) {
				Optional<Locale> fromQuery = SupportedLocale.fromLangParam(request.getParameter(LANG_PARAM));
				if (fromQuery.isPresent()) {
						return fromQuery.get();
				}

				String acceptLanguage = request.getHeader("Accept-Language");
				if (acceptLanguage != null && !acceptLanguage.isBlank()) {
						Enumeration<Locale> locales = request.getLocales();
						while (locales.hasMoreElements()) {
								Optional<Locale> matched = SupportedLocale.match(locales.nextElement());
								if (matched.isPresent()) {
										return matched.get();
								}
						}
				}

				return SupportedLocale.DEFAULT;
		}

		@Override
		public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
				// no-op
		}
}
