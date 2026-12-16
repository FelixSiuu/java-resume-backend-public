package com.felixsiu.resume.service;

import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.dto.ProjectImageDto;
import com.felixsiu.resume.model.entity.Project;
import com.felixsiu.resume.model.entity.ProjectImage;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.model.vo.ProjectImageVo;
import com.felixsiu.resume.service.oss.OssStorageService;
import com.felixsiu.resume.service.project.ProjectBaseService;
import com.felixsiu.resume.service.project.ProjectImagesBaseService;
import com.felixsiu.resume.service.tinify.TinifyCompressService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
@Slf4j
public class ProjectImagesService {
		@Autowired
		private ProjectBaseService projectBaseService;
		@Autowired
		private ProjectImagesBaseService projectImagesBaseService;
		@Autowired
		private OssStorageService ossStorageService;
		@Autowired
		private TinifyCompressService tinifyCompressService;
		@Value("${spring.profiles.active}")
		private String activeProfile;
		
		
		private static final Set<String> ALLOWED_TYPES = Set.of("image/jpg", "image/jpeg", "image/png", "image/webp");
		private static final long MAX_SIZE = 5 * 1024 * 1024; // 5MB
		private static final long MAX_SIZE_OSS = 2 * 1024 * 1024; // 2MB
		private static final String LIST_IMAGE_RESIZE = "?x-oss-process=image/resize,w_328";
		
		/**
		 * get project Hero Image ( list section & detail page )
		 *
		 * @param projectId project id
		 * @return ProjectImageVo
		 */
		public ProjectImageVo getFullSizeHeroImage(Integer projectId) {
				ProjectImage projectImage = projectImagesBaseService.getHeroImage(projectId);
				
				if (projectImage == null) {
						return null;
				}
				
				ProjectImageVo vo = new ProjectImageVo();
				String url = ossStorageService.toPublicUrl(projectImage.getImagePath());
				vo.setUrl(url);
				vo.setCaption(projectImage.getCaption());
				vo.setCaptionZhHk(projectImage.getCaptionZhHk());
				vo.setCaptionZhCn(projectImage.getCaptionZhCn());
				
				return vo;
		}
		
		/**
		 * get user all project hero images and group by project id
		 *
		 * @param projectIds project ids
		 * @return Map<Integer, ProjectImageVo>
		 */
		public Map<Integer, ProjectImageVo> getHeroImages(List<Integer> projectIds) {
				List<ProjectImage> projectImageList = projectImagesBaseService.getHeroImages(projectIds);
				Map<Integer, ProjectImageVo> map = new HashMap<>();
				if (projectImageList.isEmpty()) {
						return map;
				}
				
				for (ProjectImage p : projectImageList) {
						ProjectImageVo vo = new ProjectImageVo();
						String url = ossStorageService.toPublicUrl(p.getImagePath()) + LIST_IMAGE_RESIZE;
						vo.setUrl(url);
						vo.setCaption(p.getCaption());
						vo.setCaptionZhHk(p.getCaptionZhHk());
						vo.setCaptionZhCn(p.getCaptionZhCn());
						map.put(p.getProjectId(), vo);
				}
				
				return map;
		}
		
		/**
		 * get image key by project id
		 *
		 * @param projectId project id
		 * @return String?
		 */
		public String getHeroImageKey(Integer projectId) {
				ProjectImage projectImage = projectImagesBaseService.getHeroImage(projectId);
				return projectImage == null ? null : projectImage.getImagePath();
		}
		
		/**
		 * delete OSS object
		 *
		 * @param key image path
		 */
		public void deleteOssObject(String key, String userId) {
				try {
						ossStorageService.deleteObject(key);
				} catch (Exception e) {
						log.error("Failed to delete OSS object for update, create, delete action, userId={}", userId, e);
				}
		}
		
		/**
		 * upload file to OSS, update DB
		 *
		 * @param userId user id
		 * @param slug   project slug
		 * @param image  MultipartFile
		 * @param dto    ProjectImageDto
		 * @return void
		 * @throws IOException MultipartFile getBytes
		 */
		public BaseVo<Void> uploadHeroImage(
						String userId,
						String slug,
						MultipartFile image,
						ProjectImageDto dto
		) throws IOException {
				Project existingProject = projectBaseService.selectOneBySlug(userId, slug);
				if (existingProject == null) {
						throw new BusinessException(ErrorMap.PROJECT_NOT_FOUND);
				}
				
				if (image == null || image.isEmpty()) {
						throw new BusinessException(ErrorMap.ZERO_BYTE_FILE);
				}
				
				String contentType = image.getContentType();
				if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
						throw new BusinessException(ErrorMap.UNSUPPORTED_IMAGE_TYPE);
				}
				
				if (image.getSize() > MAX_SIZE) {
						throw new BusinessException(ErrorMap.FILE_TOO_LARGE);
				}
				
				byte[] fileData;
				
				if (image.getSize() > MAX_SIZE_OSS) {
						byte[] compressData = tinifyCompressService.compress(image.getBytes());
						
						if (compressData.length > MAX_SIZE_OSS) {
								throw new BusinessException(ErrorMap.COMPRESSED_FILE_TOO_LARGE);
						}
						
						fileData = compressData;
				} else {
						fileData = image.getBytes();
				}
				
				String fileType = contentType.split("/")[1];
				Integer projectId = existingProject.getId();
				String key = buildOSSObjectKey(userId, projectId, fileType);
				
				try {
						ossStorageService.upload(key, fileData, contentType);
				} catch (Exception e) {
						throw new BusinessException(ErrorMap.INTERNAL_ERROR);
				}
				
				Integer imageSize = fileData.length;
				ProjectImage entity = new ProjectImage();
				entity.setProjectId(projectId);
				entity.setImagePath(key);
				entity.setFileSize(imageSize);
				entity.setContentType(contentType);
				entity.setCaption(dto != null ? dto.caption() : null);
				entity.setCaptionZhHk(dto != null ? dto.captionZhHk() : null);
				entity.setCaptionZhCn(dto != null ? dto.captionZhCn() : null);
				entity.setIsHero(true);
				
				ProjectImage existingHeroImage = projectImagesBaseService.getHeroImage(projectId);
				if (existingHeroImage != null) {
						Integer existingHeroImageId = existingHeroImage.getId();
						entity.setId(existingHeroImageId);
						
						boolean updateSuccess = projectImagesBaseService.updateHeroImage(entity);
						if (!updateSuccess) {
								deleteOssObject(key, userId);
								throw new BusinessException(ErrorMap.UPDATE_FAILED);
						}
						
						try {
								ossStorageService.deleteObject(existingHeroImage.getImagePath());
						} catch (Exception e) {
								log.error("Failed to delete OSS object for update action, userId={}", userId, e);
						}
				} else {
						boolean insertSuccess = projectImagesBaseService.insertHeroImage(entity);
						if (!insertSuccess) {
								deleteOssObject(key, userId);
								throw new BusinessException(ErrorMap.CREATE_FAILED);
						}
				}
				
				return BaseVo.success(null);
		}
		
		/**
		 * update hero image caption only
		 *
		 * @param userId user id
		 * @param slug   project slug
		 * @param dto    ProjectImageDto（不可為 null；caption 可為 null / ""）
		 * @return void
		 */
		public BaseVo<Void> updateHeroCaption(String userId, String slug, ProjectImageDto dto) {
				if (dto == null) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				Project existingProject = projectBaseService.selectOneBySlug(userId, slug);
				if (existingProject == null) {
						throw new BusinessException(ErrorMap.PROJECT_NOT_FOUND);
				}
				
				ProjectImage existingHeroImage = projectImagesBaseService.getHeroImage(existingProject.getId());
				if (existingHeroImage == null) {
						throw new BusinessException(ErrorMap.NO_HERO_IMAGE);
				}
				
				String caption = StringUtils.hasText(dto.caption()) ? dto.caption() : null;
				String captionZhHk = StringUtils.hasText(dto.captionZhHk()) ? dto.captionZhHk() : null;
				String captionZhCn = StringUtils.hasText(dto.captionZhCn()) ? dto.captionZhCn() : null;
				boolean updateSuccess = projectImagesBaseService.updateHeroCaption(
								existingHeroImage.getId(), caption, captionZhHk, captionZhCn);
				if (!updateSuccess) {
						throw new BusinessException(ErrorMap.UPDATE_FAILED);
				}
				
				return BaseVo.success(null);
		}
		
		/**
		 * remove hero image
		 *
		 * @param userId user id
		 * @param slug   project slug
		 * @return void
		 */
		public BaseVo<Void> deleteHeroImage(String userId, String slug) {
				Project existingProject = projectBaseService.selectOneBySlug(userId, slug);
				if (existingProject == null) {
						throw new BusinessException(ErrorMap.PROJECT_NOT_FOUND);
				}
				
				Integer projectId = existingProject.getId();
				ProjectImage existingHeroImage = projectImagesBaseService.getHeroImage(projectId);
				if (existingHeroImage == null) {
						throw new BusinessException(ErrorMap.NO_HERO_IMAGE);
				}
				
				String imagePath = existingHeroImage.getImagePath();
				
				boolean deleteSuccess = projectImagesBaseService.deleteHeroImage(projectId, imagePath);
				if (!deleteSuccess) {
						throw new BusinessException(ErrorMap.DELETE_FAILED);
				}
				
				deleteOssObject(imagePath, userId);
				
				return BaseVo.success(null);
		}
		
		/**
		 * 新上傳 key：{@code {spring.profiles.active}/projects/{userId}/{projectId}/{uuid}.{ext}}。
		 * DB 存完整 path
		 */
		private String buildOSSObjectKey(String userId, Integer projectId, String fileType) {
				String uuid = UUID.randomUUID().toString();
				String relative = "projects/" + userId + "/" + projectId + "/" + uuid + "." + fileType;
				if (!StringUtils.hasText(activeProfile)) {
						return relative;
				}
				String prefix = activeProfile.split(",")[0].trim();
				return prefix.isEmpty() ? relative : prefix + "/" + relative;
		}
		
}
