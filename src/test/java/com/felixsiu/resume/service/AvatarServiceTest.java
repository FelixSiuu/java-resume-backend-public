package com.felixsiu.resume.service;

import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.entity.Avatar;
import com.felixsiu.resume.model.vo.AvatarVo;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.service.avatar.AvatarBaseService;
import com.felixsiu.resume.service.oss.OssStorageService;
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
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvatarServiceTest {
		
		@Mock
		private AvatarBaseService avatarBaseService;
		@Mock
		private OssStorageService ossStorageService;
		@InjectMocks
		private AvatarService avatarService;
		
		private final String userId = "user-123";
		
		@BeforeEach
		void stubActiveProfile() {
				ReflectionTestUtils.setField(avatarService, "activeProfile", "dev");
		}
		
		private Avatar existingAvatar(String imagePath) {
				Avatar avatar = new Avatar();
				avatar.setId(1);
				avatar.setUserId(userId);
				avatar.setContentType("image/jpeg");
				avatar.setFileSize(4);
				avatar.setImagePath(imagePath);
				return avatar;
		}
		
		private MockMultipartFile jpegFile(byte[] bytes) {
				return new MockMultipartFile("avatar", "avatar.jpg", "image/jpeg", bytes);
		}
		
		// ============================================================
		// getAvatarUrl
		// ============================================================
		
		@Test
		void getAvatarUrl_shouldReturnUrl_whenAvatarExists() {
				Avatar avatar = existingAvatar("avatars/user-123/1.jpeg");
				when(avatarBaseService.getAvatarByUserId(userId)).thenReturn(avatar);
				when(ossStorageService.toPublicUrl(avatar.getImagePath()))
								.thenReturn("https://bucket.oss-cn-hongkong.aliyuncs.com/avatars/user-123/1.jpeg");
				
				BaseVo<AvatarVo> result = avatarService.getAvatarUrl(userId);
				
				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData().getUrl())
								.isEqualTo("https://bucket.oss-cn-hongkong.aliyuncs.com/avatars/user-123/1.jpeg");
				verify(ossStorageService).toPublicUrl(avatar.getImagePath());
		}
		
		@Test
		void getAvatarUrl_shouldThrowNotFound_whenAvatarMissing() {
				when(avatarBaseService.getAvatarByUserId(userId)).thenReturn(null);
				
				assertThatThrownBy(() -> avatarService.getAvatarUrl(userId))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.RESOURCE_NOT_FOUND);
				
				verifyNoInteractions(ossStorageService);
		}
		
		// ============================================================
		// getAvatarBase
		// ============================================================
		
		@Test
		void getAvatarBase_shouldReturnNull_whenAvatarMissing() {
				when(avatarBaseService.getAvatarByUserId(userId)).thenReturn(null);
				
				assertThat(avatarService.getAvatarBase(userId)).isNull();
				verifyNoInteractions(ossStorageService);
		}
		
		@Test
		void getAvatarBase_shouldReturnDataUrl_whenDownloadSucceeds() throws Exception {
				Avatar avatar = existingAvatar("avatars/user-123/1.jpeg");
				byte[] bytes = "img".getBytes(StandardCharsets.UTF_8);
				when(avatarBaseService.getAvatarByUserId(userId)).thenReturn(avatar);
				when(ossStorageService.download(avatar.getImagePath())).thenReturn(bytes);
				
				String result = avatarService.getAvatarBase(userId);
				
				assertThat(result).isEqualTo(
								"data:image/jpeg;base64," + Base64.getEncoder().encodeToString(bytes)
				);
		}
		
		@Test
		void getAvatarBase_shouldReturnNull_whenDownloadFails() throws Exception {
				Avatar avatar = existingAvatar("avatars/user-123/1.jpeg");
				when(avatarBaseService.getAvatarByUserId(userId)).thenReturn(avatar);
				when(ossStorageService.download(avatar.getImagePath())).thenThrow(new RuntimeException("oss down"));
				
				assertThat(avatarService.getAvatarBase(userId)).isNull();
		}
		
		// ============================================================
		// upload validation
		// ============================================================
		
		@Test
		void upload_shouldThrow_whenFileTooLarge() {
				MockMultipartFile file = jpegFile(new byte[0]);
				MockMultipartFile large = spy(file);
				when(large.getSize()).thenReturn(2L * 1024 * 1024 + 1);
				
				assertThatThrownBy(() -> avatarService.upload(userId, large))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.FILE_TOO_LARGE);
				
				verifyNoInteractions(avatarBaseService, ossStorageService);
		}
		
		@Test
		void upload_shouldThrow_whenUnsupportedType() {
				MockMultipartFile file = new MockMultipartFile(
								"avatar", "avatar.gif", "image/gif", "x".getBytes(StandardCharsets.UTF_8)
				);
				
				assertThatThrownBy(() -> avatarService.upload(userId, file))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.UNSUPPORTED_IMAGE_TYPE);
				
				verifyNoInteractions(avatarBaseService, ossStorageService);
		}
		
		// ============================================================
		// upload / replace
		// ============================================================
		
		@Test
		void upload_shouldPutThenInsert_whenFirstUpload() throws Exception {
				byte[] bytes = "img".getBytes(StandardCharsets.UTF_8);
				MockMultipartFile file = jpegFile(bytes);
				
				when(avatarBaseService.getAvatarByUserId(userId)).thenReturn(null);
				when(avatarBaseService.insertAvatar(eq(userId), eq("image/jpeg"), eq(bytes.length), isNull(), anyString()))
								.thenReturn(true);
				
				BaseVo<Void> result = avatarService.upload(userId, file);
				
				assertThat(result.getIsSuccess()).isTrue();
				
				ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
				InOrder inOrder = inOrder(ossStorageService, avatarBaseService);
				inOrder.verify(avatarBaseService).getAvatarByUserId(userId);
				inOrder.verify(ossStorageService).upload(keyCaptor.capture(), eq(bytes), eq("image/jpeg"));
				inOrder.verify(avatarBaseService).insertAvatar(
								eq(userId), eq("image/jpeg"), eq(bytes.length), isNull(), eq(keyCaptor.getValue())
				);
				
				assertThat(keyCaptor.getValue()).startsWith("dev/avatars/" + userId + "/").endsWith(".jpeg");
				verify(avatarBaseService, never()).deleteAvatarByUserIdAndImagePath(anyString(), anyString());
				verify(ossStorageService, never()).deleteObject(anyString());
		}
		
		@Test
		void upload_shouldInsertNewThenDeleteOld_whenReplacing() throws Exception {
				byte[] bytes = "img".getBytes(StandardCharsets.UTF_8);
				MockMultipartFile file = jpegFile(bytes);
				String oldPath = "avatars/user-123/old.jpeg";
				Avatar existing = existingAvatar(oldPath);
				
				when(avatarBaseService.getAvatarByUserId(userId)).thenReturn(existing);
				when(avatarBaseService.insertAvatar(eq(userId), eq("image/jpeg"), eq(bytes.length), isNull(), anyString()))
								.thenReturn(true);
				when(avatarBaseService.deleteAvatarByUserIdAndImagePath(userId, oldPath)).thenReturn(true);
				
				BaseVo<Void> result = avatarService.upload(userId, file);
				
				assertThat(result.getIsSuccess()).isTrue();
				
				ArgumentCaptor<String> newKeyCaptor = ArgumentCaptor.forClass(String.class);
				InOrder inOrder = inOrder(ossStorageService, avatarBaseService);
				inOrder.verify(avatarBaseService).getAvatarByUserId(userId);
				inOrder.verify(ossStorageService).upload(newKeyCaptor.capture(), eq(bytes), eq("image/jpeg"));
				inOrder.verify(avatarBaseService).insertAvatar(
								eq(userId), eq("image/jpeg"), eq(bytes.length), isNull(), eq(newKeyCaptor.getValue())
				);
				inOrder.verify(avatarBaseService).deleteAvatarByUserIdAndImagePath(userId, oldPath);
				inOrder.verify(ossStorageService).deleteObject(oldPath);
				
				assertThat(newKeyCaptor.getValue()).isNotEqualTo(oldPath);
		}
		
		@Test
		void upload_shouldThrowInternalError_whenOssUploadFails() throws Exception {
				MockMultipartFile file = jpegFile("img".getBytes(StandardCharsets.UTF_8));
				when(avatarBaseService.getAvatarByUserId(userId)).thenReturn(null);
				doThrow(new RuntimeException("put failed"))
								.when(ossStorageService).upload(anyString(), any(byte[].class), anyString());
				
				assertThatThrownBy(() -> avatarService.upload(userId, file))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.INTERNAL_ERROR);
				
				verify(avatarBaseService, never()).insertAvatar(anyString(), anyString(), anyInt(), any(), anyString());
		}
		
		@Test
		void upload_shouldStillSucceed_whenOldCleanupFails() throws Exception {
				byte[] bytes = "img".getBytes(StandardCharsets.UTF_8);
				MockMultipartFile file = jpegFile(bytes);
				String oldPath = "avatars/user-123/old.jpeg";
				
				when(avatarBaseService.getAvatarByUserId(userId)).thenReturn(existingAvatar(oldPath));
				when(avatarBaseService.insertAvatar(eq(userId), eq("image/jpeg"), eq(bytes.length), isNull(), anyString()))
								.thenReturn(true);
				when(avatarBaseService.deleteAvatarByUserIdAndImagePath(userId, oldPath)).thenReturn(false);
				doThrow(new RuntimeException("delete failed")).when(ossStorageService).deleteObject(oldPath);
				
				BaseVo<Void> result = avatarService.upload(userId, file);
				
				assertThat(result.getIsSuccess()).isTrue();
				verify(ossStorageService).upload(anyString(), eq(bytes), eq("image/jpeg"));
				verify(avatarBaseService).insertAvatar(eq(userId), eq("image/jpeg"), eq(bytes.length), isNull(), anyString());
		}
		
		// ============================================================
		// delete
		// ============================================================
		
		@Test
		void delete_shouldRemoveDbThenOss() {
				String path = "avatars/user-123/1.jpeg";
				when(avatarBaseService.getAvatarByUserId(userId)).thenReturn(existingAvatar(path));
				when(avatarBaseService.deleteAvatarByUserIdAndImagePath(userId, path)).thenReturn(true);
				
				BaseVo<Void> result = avatarService.delete(userId);
				
				assertThat(result.getIsSuccess()).isTrue();
				
				InOrder inOrder = inOrder(avatarBaseService, ossStorageService);
				inOrder.verify(avatarBaseService).deleteAvatarByUserIdAndImagePath(userId, path);
				inOrder.verify(ossStorageService).deleteObject(path);
		}
		
		@Test
		void delete_shouldThrowNotFound_whenAvatarMissing() {
				when(avatarBaseService.getAvatarByUserId(userId)).thenReturn(null);
				
				assertThatThrownBy(() -> avatarService.delete(userId))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getError())
								.isEqualTo(ErrorMap.RESOURCE_NOT_FOUND);
				
				verify(ossStorageService, never()).deleteObject(anyString());
		}
		
		@Test
		void delete_shouldSucceed_whenOssDeleteFails() {
				String path = "avatars/user-123/1.jpeg";
				when(avatarBaseService.getAvatarByUserId(userId)).thenReturn(existingAvatar(path));
				when(avatarBaseService.deleteAvatarByUserIdAndImagePath(userId, path)).thenReturn(true);
				doThrow(new RuntimeException("oss delete failed")).when(ossStorageService).deleteObject(path);
				
				BaseVo<Void> result = avatarService.delete(userId);
				
				assertThat(result.getIsSuccess()).isTrue();
		}
}
