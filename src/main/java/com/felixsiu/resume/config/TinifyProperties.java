package com.felixsiu.resume.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.tinify")
@Data
public class TinifyProperties {
		private String apiKey;
}
