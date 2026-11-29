package com.felixsiu.resume.service;

import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.entity.Avatar;
import com.felixsiu.resume.model.vo.AvatarVo;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.service.avatar.AvatarBaseService;
import com.felixsiu.resume.service.oss.OssStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.Set;

@Slf4j
@Service
public class AvatarService {
		@Autowired
		private AvatarBaseService avatarBaseService;
		@Autowired
		private OssStorageService ossStorageService;
		@Value("${spring.profiles.active}")
		private String activeProfile;
		
		private static final Set<String> ALLOWED_TYPES = Set.of("image/jpg", "image/jpeg", "image/png");
		private static final long MAX_SIZE = 2 * 1024 * 1024; // 2MB
		
		
		/**
		 * get avatar url (for front end)
		 *
		 * @param userId user id
		 * @return AvatarVo
		 */
		public BaseVo<AvatarVo> getAvatarUrl(String userId) {
				Avatar avatar = avatarBaseService.getAvatarByUserId(userId);
				
				if (avatar == null) {
						throw new BusinessException(ErrorMap.RESOURCE_NOT_FOUND);
				}
				
				String url = ossStorageService.toPublicUrl(avatar.getImagePath());
				
				AvatarVo avatarVo = new AvatarVo();
				avatarVo.setUrl(url);
				
				return BaseVo.success(avatarVo);
		}
		
		/**
		 * get image base64 data for PDF
		 *
		 * @param userId user id
		 * @return base64 image
		 */
		public String getAvatarBase(String userId) {
				Avatar avatar = avatarBaseService.getAvatarByUserId(userId);
				if (avatar == null) {
						return null;
				}
				
				try {
						byte[] imageData = ossStorageService.download(avatar.getImagePath());
						return "data:" + avatar.getContentType() + ";base64," + Base64.getEncoder().encodeToString(imageData);
				} catch (Exception e) {
						log.error("Failed to download avatar for PDF, userId={}", userId, e);
						return null;
				}
		}
		
		/**
		 * upload file to OSS, update DB
		 *
		 * @param userId user id
		 * @param file   MultipartFile
		 * @return void
		 * @throws IOException MultipartFile getBytes
		 */
		public BaseVo<Void> upload(String userId, MultipartFile file) throws IOException {
				if (file.getSize() > MAX_SIZE) {
						throw new BusinessException(ErrorMap.FILE_TOO_LARGE);
				}
				
				String contentType = file.getContentType();
				if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
						throw new BusinessException(ErrorMap.UNSUPPORTED_IMAGE_TYPE);
				}
				
				Avatar existing = avatarBaseService.getAvatarByUserId(userId);
				Integer fileSize = (int) file.getSize();
				byte[] fileData = file.getBytes();
				String fileType = contentType.split("/")[1];
				String key = buildAvatarObjectKey(userId, fileType);
				
				try {
						ossStorageService.upload(key, fileData, contentType);
				} catch (Exception e) {
						throw new BusinessException(ErrorMap.INTERNAL_ERROR);
				}
				
				boolean insertRowSuccess = avatarBaseService.insertAvatar(userId, contentType, fileSize, null, key);
				if (!insertRowSuccess) {
						throw new BusinessException(ErrorMap.CREATE_FAILED);
				}
				
				if (existing != null) {
						String existingImagePath = existing.getImagePath();
						
						boolean deleteRowSuccess = avatarBaseService.deleteAvatarByUserIdAndImagePath(userId, existingImagePath);
						if (!deleteRowSuccess) {
								log.error("Failed to delete avatar row after upload");
						}
						
						try {
								ossStorageService.deleteObject(existingImagePath);
						} catch (Exception e) {
								log.error("Failed to delete OSS object for update action,  userId={}", userId, e);
						}
				}
				
				return BaseVo.success(null);
		}
		
		/**
		 * delete OSS object & DB row
		 *
		 * @param userId user id
		 * @return void
		 */
		public BaseVo<Void> delete(String userId) {
				
				Avatar existing = avatarBaseService.getAvatarByUserId(userId);
				if (existing == null) {
						throw new BusinessException(ErrorMap.RESOURCE_NOT_FOUND);
				}
				
				boolean deleteRowSuccess = avatarBaseService.deleteAvatarByUserIdAndImagePath(userId, existing.getImagePath());
				if (!deleteRowSuccess) {
						throw new BusinessException(ErrorMap.DELETE_FAILED);
				}
				
				try {
						ossStorageService.deleteObject(existing.getImagePath());
				} catch (Exception e) {
						log.error("Failed to delete OSS object, userId={}", userId, e);
				}
				
				return BaseVo.success(null);
		}
		
		/**
		 * 新上傳 key：{@code {spring.profiles.active}/avatars/{userId}/{millis}.{ext}}。
		 * DB 存完整 path，舊無前綴物件不受影響。
		 */
		private String buildAvatarObjectKey(String userId, String fileType) {
				String relative = "avatars/" + userId + "/" + System.currentTimeMillis() + "." + fileType;
				if (!StringUtils.hasText(activeProfile)) {
						return relative;
				}
				String prefix = activeProfile.split(",")[0].trim();
				return prefix.isEmpty() ? relative : prefix + "/" + relative;
		}
}
