package com.felixsiu.resume.config;

import com.tinify.Tinify;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TinifyConfig {
		@Autowired
		private TinifyProperties tinifyProperties;
		
		@PostConstruct
		public void tinifyInit() {
				Tinify.setKey(tinifyProperties.getApiKey());
		}
}
