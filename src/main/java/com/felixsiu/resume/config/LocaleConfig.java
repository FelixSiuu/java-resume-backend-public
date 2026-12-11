package com.felixsiu.resume.config;

import com.felixsiu.resume.i18n.SupportedLocale;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;

@Configuration
public class LocaleConfig {
		
		@Bean
		public LocaleResolver localeResolver() {
				return new AppLocaleResolver();
		}
		
		@Bean
		public MessageSource messageSource() {
				ReloadableResourceBundleMessageSource source = new ReloadableResourceBundleMessageSource();
				source.setBasename("classpath:messages");
				source.setDefaultEncoding("UTF-8");
				source.setFallbackToSystemLocale(false); // 不跟 OS 語系走fallback
				source.setDefaultLocale(SupportedLocale.EN); // 最終: en(messages.properties / message_en)
				return source;
		}
}
