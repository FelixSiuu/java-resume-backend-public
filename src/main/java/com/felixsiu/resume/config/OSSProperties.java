package com.felixsiu.resume.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.oss")
@Data
public class OSSProperties {
		private String region;
		private String bucket;
		private String endpoint;
		private String endpointInternal;
		private String accessKey;
		private String accessSecret;
}
