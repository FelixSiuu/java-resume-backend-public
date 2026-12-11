package com.felixsiu.resume.i18n;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Component
public class ErrorMessageResolver {
		@Autowired
		private MessageSource messageSource;
		
		public String resolve(String code) {
				return resolve(code, null);
		}
		
		/**
		 * {@code LocaleContextHolder.getLocale() }會是 {@code SupportedLocale} 之一。
		 * 返回的message先找en，後zh-HK，全部都沒設定的話直接返回CODE本身
		 *
		 * @param code ErrorMap.getCode
		 * @param args 供MessageFormat使用
		 * @return String
		 */
		public String resolve(String code, Object[] args) {
				Locale requestLocale = LocaleContextHolder.getLocale();
				
				String message = messageSource.getMessage(code, args, null, requestLocale);
				if (StringUtils.hasText(message)) {
						return message;
				}
				
				if (!SupportedLocale.EN.equals(requestLocale)) {
						message = messageSource.getMessage(code, args, null, SupportedLocale.EN);
						if (StringUtils.hasText(message)) {
								return message;
						}
				}
				
				if (!SupportedLocale.ZH_HK.equals(requestLocale)) {
						message = messageSource.getMessage(code, args, null, SupportedLocale.ZH_HK);
						if (StringUtils.hasText(message)) {
								return message;
						}
				}
				
				return code;
		}
}
