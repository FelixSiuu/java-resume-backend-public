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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectImagesServiceTest {
		
		private static final long TWO_MB = 2L * 1024 * 1024;
		private static final long FIVE_MB = 5L * 1024 * 1024;
		
		@Mock
		private ProjectBaseService projectBaseService;
		@Mock
		private ProjectImagesBaseService projectImagesBaseService;
		@Mock
		private OssStorageService ossStorageService;
		@Mock
		private TinifyCompressService tinifyCompressService;
		@InjectMocks
		private ProjectImagesService projectImagesService;
		
		private final String userId = "user-123";
		private final String slug = "my-project";
		
		@BeforeEach
		void stubActiveProfile() {
				ReflectionTestUtils.setField(projectImagesService, "activeProfile", "dev");
		}
		
		private Project project(Integer id) {
				Project project = new Project();
				project.setId(id);
				project.setSlug(slug);
				project.setUserId(userId);
				return project;
		}
		
		private ProjectImage hero(Integer id, Integer projectId, String imagePath) {
				ProjectImage image = new ProjectImage();
				image.setId(id);
				image.setProjectId(projectId);
				image.setImagePath(imagePath);
				image.setCaption("old caption");
				image.setIsHero(true);
				image.setContentType("image/jpeg");
				image.setFileSize(4);
				return image;
		}
		
		private MockMultipartFile jpegFile(byte[] bytes) {
				return new MockMultipartFile("file", "hero.jpg", "image/jpeg", bytes);
		}
		
		/** getSize 與實際 bytes 脫鉤，用來測 2–5MB / >5MB 分支而不真的配置大陣列。 */
		private MockMultipartFile jpegFileWithReportedSize(byte[] bytes, long reportedSize) {
				MockMultipartFile file = spy(jpegFile(bytes));
				when(file.isEmpty()).thenReturn(bytes.length == 0);
				when(file.getSize()).thenReturn(reportedSize);
				return file;
		}
		
		// ============================================================
		// getFullSizeHeroImage / getHeroImages / getHeroImageKey
		// ============================================================
		
		@Test
		void getFullSizeHeroImage_shouldReturnNull_whenMissing() {
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(null);
				
				assertThat(projectImagesService.getFullSizeHeroImage(10)).isNull();
				verifyNoInteractions(ossStorageService);
		}
		
		@Test
		void getFullSizeHeroImage_shouldReturnUrlWithoutResize() {
				ProjectImage image = hero(1, 10, "dev/projects/user-123/10/a.jpeg");
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(image);
				when(ossStorageService.toPublicUrl(image.getImagePath()))
								.thenReturn("https://bucket.example/" + image.getImagePath());
				
				ProjectImageVo vo = projectImagesService.getFullSizeHeroImage(10);
				
				assertThat(vo.getUrl()).isEqualTo("https://bucket.example/" + image.getImagePath());
				assertThat(vo.getCaption()).isEqualTo("old caption");
				assertThat(vo.getUrl()).doesNotContain("x-oss-process");
		}
		
		@Test
		void getHeroImages_shouldKeyByProjectId_andAppendResize() {
				ProjectImage image = hero(99, 10, "dev/projects/user-123/10/a.jpeg");
				when(projectImagesBaseService.getHeroImages(List.of(10, 11))).thenReturn(List.of(image));
				when(ossStorageService.toPublicUrl(image.getImagePath()))
								.thenReturn("https://bucket.example/" + image.getImagePath());
				
				Map<Integer, ProjectImageVo> map = projectImagesService.getHeroImages(List.of(10, 11));
				
				assertThat(map).containsOnlyKeys(10);
				assertThat(map.get(10).getUrl()).isEqualTo(
								"https://bucket.example/" + image.getImagePath() + "?x-oss-process=image/resize,w_328"
				);
				assertThat(map).doesNotContainKey(99);
		}
		
		@Test
		void getHeroImageKey_shouldReturnPathOrNull() {
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(null);
				assertThat(projectImagesService.getHeroImageKey(10)).isNull();
				
				ProjectImage image = hero(1, 10, "dev/projects/user-123/10/a.jpeg");
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(image);
				assertThat(projectImagesService.getHeroImageKey(10)).isEqualTo(image.getImagePath());
		}
		
		// ============================================================
		// uploadHeroImage validation
		// ============================================================
		
		@Test
		void uploadHeroImage_shouldThrow_whenProjectNotFound() {
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(null);
				
				assertThatThrownBy(() -> projectImagesService.uploadHeroImage(
								userId, slug, jpegFile("x".getBytes(StandardCharsets.UTF_8)), new ProjectImageDto("c", null, null)
				))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.PROJECT_NOT_FOUND);
				
				verifyNoInteractions(ossStorageService, projectImagesBaseService, tinifyCompressService);
		}
		
		@Test
		void uploadHeroImage_shouldThrow_whenFileEmpty() {
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				MockMultipartFile empty = new MockMultipartFile("file", "hero.jpg", "image/jpeg", new byte[0]);
				
				assertThatThrownBy(() -> projectImagesService.uploadHeroImage(userId, slug, empty, null))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.ZERO_BYTE_FILE);
				
				verifyNoInteractions(ossStorageService, projectImagesBaseService, tinifyCompressService);
		}
		
		@Test
		void uploadHeroImage_shouldThrow_whenFileExceedsHardLimit() {
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				MockMultipartFile large = jpegFileWithReportedSize(
								"x".getBytes(StandardCharsets.UTF_8), FIVE_MB + 1
				);
				
				assertThatThrownBy(() -> projectImagesService.uploadHeroImage(userId, slug, large, null))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.FILE_TOO_LARGE);
				
				verifyNoInteractions(ossStorageService, projectImagesBaseService, tinifyCompressService);
		}
		
		@Test
		void uploadHeroImage_shouldThrow_whenUnsupportedType() {
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				MockMultipartFile file = new MockMultipartFile(
								"file", "hero.gif", "image/gif", "x".getBytes(StandardCharsets.UTF_8)
				);
				
				assertThatThrownBy(() -> projectImagesService.uploadHeroImage(userId, slug, file, null))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.UNSUPPORTED_IMAGE_TYPE);
				
				verifyNoInteractions(ossStorageService, projectImagesBaseService, tinifyCompressService);
		}
		
		// ============================================================
		// uploadHeroImage tinify compress
		// ============================================================
		
		@Test
		void uploadHeroImage_shouldSkipTinify_whenWithinOssLimit() throws Exception {
				byte[] bytes = "img".getBytes(StandardCharsets.UTF_8);
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(null);
				when(projectImagesBaseService.insertHeroImage(any(ProjectImage.class))).thenReturn(true);
				
				projectImagesService.uploadHeroImage(userId, slug, jpegFile(bytes), null);
				
				verify(tinifyCompressService, never()).compress(any());
				verify(ossStorageService).upload(anyString(), eq(bytes), eq("image/jpeg"));
		}
		
		@Test
		void uploadHeroImage_shouldCompressThenUpload_whenBetween2And5Mb() throws Exception {
				byte[] source = "raw-image".getBytes(StandardCharsets.UTF_8);
				byte[] compressed = "tiny".getBytes(StandardCharsets.UTF_8);
				MockMultipartFile file = jpegFileWithReportedSize(source, TWO_MB + 1);
				
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(tinifyCompressService.compress(source)).thenReturn(compressed);
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(null);
				when(projectImagesBaseService.insertHeroImage(any(ProjectImage.class))).thenReturn(true);
				
				BaseVo<Void> result = projectImagesService.uploadHeroImage(userId, slug, file, null);
				
				assertThat(result.getIsSuccess()).isTrue();
				verify(tinifyCompressService).compress(source);
				verify(ossStorageService).upload(anyString(), eq(compressed), eq("image/jpeg"));
				
				ArgumentCaptor<ProjectImage> entityCaptor = ArgumentCaptor.forClass(ProjectImage.class);
				verify(projectImagesBaseService).insertHeroImage(entityCaptor.capture());
				assertThat(entityCaptor.getValue().getFileSize()).isEqualTo(compressed.length);
		}
		
		@Test
		void uploadHeroImage_shouldThrow_whenCompressedStillTooLarge() throws Exception {
				byte[] source = "raw-image".getBytes(StandardCharsets.UTF_8);
				byte[] stillLarge = new byte[(int) TWO_MB + 1];
				Arrays.fill(stillLarge, (byte) 1);
				MockMultipartFile file = jpegFileWithReportedSize(source, TWO_MB + 1);
				
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(tinifyCompressService.compress(source)).thenReturn(stillLarge);
				
				assertThatThrownBy(() -> projectImagesService.uploadHeroImage(userId, slug, file, null))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.COMPRESSED_FILE_TOO_LARGE);
				
				verify(tinifyCompressService).compress(source);
				verifyNoInteractions(ossStorageService, projectImagesBaseService);
		}
		
		@Test
		void uploadHeroImage_shouldPropagate_whenCompressFails() throws Exception {
				byte[] source = "raw-image".getBytes(StandardCharsets.UTF_8);
				MockMultipartFile file = jpegFileWithReportedSize(source, TWO_MB + 1);
				
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(tinifyCompressService.compress(source))
								.thenThrow(new BusinessException(ErrorMap.COMPRESSED_FILE_FAILED));
				
				assertThatThrownBy(() -> projectImagesService.uploadHeroImage(userId, slug, file, null))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.COMPRESSED_FILE_FAILED);
				
				verify(tinifyCompressService).compress(source);
				verifyNoInteractions(ossStorageService, projectImagesBaseService);
		}
		
		// ============================================================
		// uploadHeroImage insert / replace
		// ============================================================
		
		@Test
		void uploadHeroImage_shouldInsert_whenNoExistingHero() throws Exception {
				byte[] bytes = "img".getBytes(StandardCharsets.UTF_8);
				MockMultipartFile file = jpegFile(bytes);
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(null);
				when(projectImagesBaseService.insertHeroImage(any(ProjectImage.class))).thenReturn(true);
				
				BaseVo<Void> result = projectImagesService.uploadHeroImage(
								userId, slug, file, new ProjectImageDto("caption", null, null)
				);
				
				assertThat(result.getIsSuccess()).isTrue();
				
				ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
				verify(ossStorageService).upload(keyCaptor.capture(), eq(bytes), eq("image/jpeg"));
				assertThat(keyCaptor.getValue()).startsWith("dev/projects/user-123/10/");
				assertThat(keyCaptor.getValue()).endsWith(".jpeg");
				
				ArgumentCaptor<ProjectImage> entityCaptor = ArgumentCaptor.forClass(ProjectImage.class);
				verify(projectImagesBaseService).insertHeroImage(entityCaptor.capture());
				ProjectImage saved = entityCaptor.getValue();
				assertThat(saved.getProjectId()).isEqualTo(10);
				assertThat(saved.getImagePath()).isEqualTo(keyCaptor.getValue());
				assertThat(saved.getCaption()).isEqualTo("caption");
				assertThat(saved.getIsHero()).isTrue();
				assertThat(saved.getContentType()).isEqualTo("image/jpeg");
				assertThat(saved.getFileSize()).isEqualTo(bytes.length);
				
				verify(projectImagesBaseService, never()).updateHeroImage(any());
				verify(ossStorageService, never()).deleteObject(anyString());
				verify(tinifyCompressService, never()).compress(any());
		}
		
		@Test
		void uploadHeroImage_shouldUpdateThenDeleteOldOss_whenHeroExists() throws Exception {
				byte[] bytes = "new".getBytes(StandardCharsets.UTF_8);
				MockMultipartFile file = jpegFile(bytes);
				String oldPath = "dev/projects/user-123/10/old.jpeg";
				ProjectImage existing = hero(5, 10, oldPath);
				
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(existing);
				when(projectImagesBaseService.updateHeroImage(any(ProjectImage.class))).thenReturn(true);
				
				BaseVo<Void> result = projectImagesService.uploadHeroImage(userId, slug, file, null);
				
				assertThat(result.getIsSuccess()).isTrue();
				
				ArgumentCaptor<String> newKeyCaptor = ArgumentCaptor.forClass(String.class);
				verify(ossStorageService).upload(newKeyCaptor.capture(), eq(bytes), eq("image/jpeg"));
				
				ArgumentCaptor<ProjectImage> entityCaptor = ArgumentCaptor.forClass(ProjectImage.class);
				verify(projectImagesBaseService).updateHeroImage(entityCaptor.capture());
				assertThat(entityCaptor.getValue().getId()).isEqualTo(5);
				assertThat(entityCaptor.getValue().getImagePath()).isEqualTo(newKeyCaptor.getValue());
				
				InOrder inOrder = inOrder(ossStorageService, projectImagesBaseService);
				inOrder.verify(ossStorageService).upload(anyString(), any(), anyString());
				inOrder.verify(projectImagesBaseService).updateHeroImage(any());
				inOrder.verify(ossStorageService).deleteObject(oldPath);
		}
		
		@Test
		void uploadHeroImage_shouldCleanupNewOss_whenInsertFails() throws Exception {
				byte[] bytes = "img".getBytes(StandardCharsets.UTF_8);
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(null);
				when(projectImagesBaseService.insertHeroImage(any(ProjectImage.class))).thenReturn(false);
				
				assertThatThrownBy(() -> projectImagesService.uploadHeroImage(userId, slug, jpegFile(bytes), null))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.CREATE_FAILED);
				
				ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
				verify(ossStorageService).upload(keyCaptor.capture(), any(), anyString());
				verify(ossStorageService).deleteObject(keyCaptor.getValue());
		}
		
		@Test
		void uploadHeroImage_shouldCleanupNewOss_whenUpdateFails() throws Exception {
				byte[] bytes = "img".getBytes(StandardCharsets.UTF_8);
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(hero(5, 10, "old.jpeg"));
				when(projectImagesBaseService.updateHeroImage(any(ProjectImage.class))).thenReturn(false);
				
				assertThatThrownBy(() -> projectImagesService.uploadHeroImage(userId, slug, jpegFile(bytes), null))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.UPDATE_FAILED);
				
				ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
				verify(ossStorageService).upload(keyCaptor.capture(), any(), anyString());
				verify(ossStorageService).deleteObject(keyCaptor.getValue());
				verify(ossStorageService, never()).deleteObject("old.jpeg");
		}
		
		// ============================================================
		// deleteHeroImage
		// ============================================================
		
		@Test
		void deleteHeroImage_shouldThrow_whenProjectNotFound() {
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(null);
				
				assertThatThrownBy(() -> projectImagesService.deleteHeroImage(userId, slug))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.PROJECT_NOT_FOUND);
				
				verifyNoInteractions(projectImagesBaseService, ossStorageService);
		}
		
		@Test
		void deleteHeroImage_shouldThrow_whenHeroMissing() {
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(null);
				
				assertThatThrownBy(() -> projectImagesService.deleteHeroImage(userId, slug))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.NO_HERO_IMAGE);
				
				verify(projectImagesBaseService, never()).deleteHeroImage(anyInt(), anyString());
				verifyNoInteractions(ossStorageService);
		}
		
		@Test
		void deleteHeroImage_shouldDeleteDbThenOss() {
				String path = "dev/projects/user-123/10/a.jpeg";
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(hero(1, 10, path));
				when(projectImagesBaseService.deleteHeroImage(10, path)).thenReturn(true);
				
				BaseVo<Void> result = projectImagesService.deleteHeroImage(userId, slug);
				
				assertThat(result.getIsSuccess()).isTrue();
				
				InOrder inOrder = inOrder(projectImagesBaseService, ossStorageService);
				inOrder.verify(projectImagesBaseService).deleteHeroImage(10, path);
				inOrder.verify(ossStorageService).deleteObject(path);
		}
		
		// ============================================================
		// updateHeroCaption
		// ============================================================
		
		@Test
		void updateHeroCaption_shouldThrow_whenDtoNull() {
				assertThatThrownBy(() -> projectImagesService.updateHeroCaption(userId, slug, null))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.MISSING_PARAM);
				
				verifyNoInteractions(projectBaseService, projectImagesBaseService, ossStorageService);
		}
		
		@Test
		void updateHeroCaption_shouldThrow_whenProjectNotFound() {
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(null);
				
				assertThatThrownBy(() -> projectImagesService.updateHeroCaption(
								userId, slug, new ProjectImageDto("caption", null, null)
				))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.PROJECT_NOT_FOUND);
				
				verifyNoInteractions(projectImagesBaseService, ossStorageService);
		}
		
		@Test
		void updateHeroCaption_shouldThrow_whenHeroMissing() {
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(null);
				
				assertThatThrownBy(() -> projectImagesService.updateHeroCaption(
								userId, slug, new ProjectImageDto("caption", null, null)
				))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.NO_HERO_IMAGE);
				
				verify(projectImagesBaseService, never()).updateHeroCaption(anyInt(), any(), any(), any());
		}
		
		@Test
		void updateHeroCaption_shouldPersistCaption() {
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(hero(1, 10, "path.jpeg"));
				when(projectImagesBaseService.updateHeroCaption(1, "new caption", null, null)).thenReturn(true);
				
				BaseVo<Void> result = projectImagesService.updateHeroCaption(
								userId, slug, new ProjectImageDto("new caption", null, null)
				);
				
				assertThat(result.getIsSuccess()).isTrue();
				verify(projectImagesBaseService).updateHeroCaption(1, "new caption", null, null);
				verifyNoInteractions(ossStorageService);
		}
		
		@Test
		void updateHeroCaption_shouldStoreNull_whenCaptionNullOrBlank() {
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(project(10));
				when(projectImagesBaseService.getHeroImage(10)).thenReturn(hero(1, 10, "path.jpeg"));
				when(projectImagesBaseService.updateHeroCaption(1, null, null, null)).thenReturn(true);
				
				assertThat(projectImagesService.updateHeroCaption(userId, slug, new ProjectImageDto(null, null, null)).getIsSuccess())
								.isTrue();
				assertThat(projectImagesService.updateHeroCaption(userId, slug, new ProjectImageDto("", null, null)).getIsSuccess())
								.isTrue();
				assertThat(projectImagesService.updateHeroCaption(userId, slug, new ProjectImageDto("   ", null, null)).getIsSuccess())
								.isTrue();
				
				verify(projectImagesBaseService, times(3)).updateHeroCaption(1, null, null, null);
		}
}
