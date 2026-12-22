package com.felixsiu.resume.i18n;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 錯誤出口專用：把 {@code ErrorMap} code 轉成當前語系文案。
 * 實際取文案委派 {@link LocaleMessageResolver}。
 */
@Component
public class ErrorMessageResolver {
		@Autowired
		private LocaleMessageResolver localeMessageResolver;
		
		public String resolve(String code) {
				return localeMessageResolver.resolve(code);
		}
		
		/**
		 * @param code ErrorMap.getCode
		 * @param args 供 MessageFormat 使用
		 * @return String
		 */
		public String resolve(String code, Object[] args) {
				return localeMessageResolver.resolve(code, args);
		}
}
