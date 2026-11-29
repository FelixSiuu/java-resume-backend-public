package com.felixsiu.resume.service;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.credentials.StaticCredentialsProvider;
import com.aliyun.sdk.service.oss2.models.DeleteObjectRequest;
import com.aliyun.sdk.service.oss2.models.GetObjectRequest;
import com.aliyun.sdk.service.oss2.models.GetObjectResult;
import com.aliyun.sdk.service.oss2.models.PutObjectRequest;
import com.aliyun.sdk.service.oss2.transport.BinaryData;
import com.aliyun.sdk.service.oss2.utils.IOUtils;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.charset.StandardCharsets;

@Disabled
@SpringBootTest
public class SimpleOSSTest {
		
		@Value("${app.oss.region}")
		private String region;
		@Value("${app.oss.bucket}")
		private String bucket;
		@Value("${app.oss.access-key}")
		private String accessKey;
		@Value("${app.oss.access-secret}")
		private String accessSecret;
		@Value("${app.oss.endpoint}")
		private String endPoint;
		
		String objectKey = "test/hello.txt";
		String content = "testing Hello OSS";
		
		@Test
		public void testSimpleOSS() throws Exception {
				try (OSSClient client = OSSClient.newBuilder()
								.credentialsProvider(new StaticCredentialsProvider(accessKey, accessSecret))
								.region(region)
								.endpoint(endPoint)
								.build()
				) {
						boolean uploaded = false;
						try {
								client.putObject(PutObjectRequest.newBuilder()
												.bucket(bucket)
												.key(objectKey)
												.body(BinaryData.fromString(content))
												.build());
								uploaded = true;
								System.out.println("Object uploaded");
								
								String downloaded;
								try (GetObjectResult result = client.getObject(GetObjectRequest.newBuilder()
												.bucket(bucket)
												.key(objectKey)
												.build())) {
										downloaded = new String(IOUtils.toByteArray(result.body()), StandardCharsets.UTF_8);
								}
								if (!content.equals(downloaded)) {
										throw new IllegalStateException("Downloaded content does not match uploaded content");
								}
								System.out.println("Downloaded content: " + downloaded);
						} finally {
								if (uploaded) {
										client.deleteObject(DeleteObjectRequest.newBuilder()
														.bucket(bucket)
														.key(objectKey)
														.build());
										System.out.println("Object deleted");
								}
						}
				}
				
				System.out.println("Quick start completed");
		}
}
