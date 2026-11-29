package com.felixsiu.resume.service.oss;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.models.*;
import com.aliyun.sdk.service.oss2.transport.BinaryData;
import com.aliyun.sdk.service.oss2.utils.IOUtils;
import com.felixsiu.resume.config.OSSProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class OssStorageService {
		@Autowired
		private OSSClient ossClient;
		@Autowired
		private OSSProperties ossProperties;
		
		/**
		 * handle OSS client upload
		 *
		 * @param key         image relative path
		 * @param data        image data (byte[])
		 * @param contentType image type
		 */
		public void upload(String key, byte[] data, String contentType) {
				PutObjectResult result = ossClient.putObject(
								PutObjectRequest.newBuilder()
												.bucket(ossProperties.getBucket())
												.key(key)
												.body(BinaryData.fromBytes(data))
												.contentType(contentType)
												.build());
				
				log.info("Uploaded object to OSS: {}", result.statusCode());
		}
		
		/**
		 * handle OSS client download image for PDF preview
		 *
		 * @param key image relative path
		 * @return byte[] data
		 */
		public byte[] download(String key) throws Exception {
				GetObjectResult result = ossClient.getObject(
								GetObjectRequest.newBuilder()
												.bucket(ossProperties.getBucket())
												.key(key)
												.build());
				
				byte[] data = IOUtils.toByteArray(result.body());
				
				log.info("Download object from OSS: {}", result.statusCode());
				
				return data;
		}
		
		/**
		 * delete OSS object
		 *
		 * @param key image relative path
		 */
		public void deleteObject(String key) {
				DeleteObjectResult result = ossClient.deleteObject(DeleteObjectRequest.newBuilder()
								.bucket(ossProperties.getBucket())
								.key(key)
								.build());
				
				log.info("Delete OSS object: {}", result.statusCode());
		}
		
		/**
		 * get image URL for front end
		 *
		 * @param relativePath image relative path
		 * @return URL
		 */
		public String toPublicUrl(String relativePath) {
				String PROTOCOL = "https://";
				return PROTOCOL + ossProperties.getBucket() + "." + ossProperties.getEndpoint() + "/" + relativePath;
		}
}
