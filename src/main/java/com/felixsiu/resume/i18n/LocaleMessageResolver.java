package com.felixsiu.resume.i18n;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;

/**
 * 依 {@code LocaleContextHolder} 從 {@code messages*} 取文案。
 * 供錯誤出口、帳戶提示、帳戶郵件共用。
 */
@Component
public class LocaleMessageResolver {
		@Autowired
		private MessageSource messageSource;
		
		public String resolve(String key) {
				return resolve(key, null);
		}
		
		/**
		 * {@code LocaleContextHolder.getLocale()} 會是 {@code SupportedLocale} 之一。
		 * 返回的 message 先找 en，後 zh-HK，全部都沒設定的話直接返回 key 本身。
		 *
		 * @param key  messages key
		 * @param args 供 MessageFormat 使用
		 * @return String
		 */
		public String resolve(String key, Object[] args) {
				Locale requestLocale = LocaleContextHolder.getLocale();
				
				String message = messageSource.getMessage(key, args, null, requestLocale);
				if (StringUtils.hasText(message)) {
						return message;
				}
				
				if (!SupportedLocale.EN.equals(requestLocale)) {
						message = messageSource.getMessage(key, args, null, SupportedLocale.EN);
						if (StringUtils.hasText(message)) {
								return message;
						}
				}
				
				if (!SupportedLocale.ZH_HK.equals(requestLocale)) {
						message = messageSource.getMessage(key, args, null, SupportedLocale.ZH_HK);
						if (StringUtils.hasText(message)) {
								return message;
						}
				}
				
				return key;
		}
}
