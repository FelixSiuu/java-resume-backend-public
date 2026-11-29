package com.felixsiu.resume.config;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.credentials.StaticCredentialsProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OSSConfig {
		@Autowired
		private OSSProperties ossProperties;
		@Value("${spring.profiles.active}")
		private String activeProfile;
		
		@Bean
		public OSSClient ossClient() {
				String endpoint = activeProfile.equals("prod") ? ossProperties.getEndpointInternal() : ossProperties.getEndpoint();
				
				return OSSClient.newBuilder()
								.credentialsProvider(new StaticCredentialsProvider(
												ossProperties.getAccessKey(), ossProperties.getAccessSecret())
								)
								.region(ossProperties.getRegion())
								.endpoint(endpoint)
								.build();
		}
}
