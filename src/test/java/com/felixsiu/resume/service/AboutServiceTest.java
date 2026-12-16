package com.felixsiu.resume.service;

import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.i18n.SupportedLocale;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.dto.AboutDto;
import com.felixsiu.resume.model.entity.About;
import com.felixsiu.resume.model.vo.AboutPublicVo;
import com.felixsiu.resume.model.vo.AboutVo;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.service.about.AboutBaseService;
import com.felixsiu.resume.utils.CacheKeys;
import com.felixsiu.resume.utils.MyRedisTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AboutServiceTest {
		
		@Mock
		private AboutBaseService aboutBaseService;
		
		@Mock
		private MyRedisTemplate myRedisTemplate;
		
		@InjectMocks
		private AboutService aboutService;
		
		private final String userId = "test-user-123";
		
		@AfterEach
		void clearLocale() {
				LocaleContextHolder.resetLocaleContext();
		}
		
		private About createAbout(
						Integer id,
						String paragraph,
						String paragraphZhHk,
						String paragraphZhCn,
						LocalDateTime createTime,
						LocalDateTime updateTime
		) {
				About about = new About();
				about.setId(id);
				about.setUserId(userId);
				about.setParagraph(paragraph);
				about.setParagraphZhHk(paragraphZhHk);
				about.setParagraphZhCn(paragraphZhCn);
				about.setCreateTime(createTime);
				about.setUpdateTime(updateTime);
				return about;
		}
		
		@Nested
		class GetAboutMeForAdmin {
				
				@Test
				void shouldReturnAboutList_whenUserExists() {
						LocalDateTime createTime1 = LocalDateTime.of(2024, 1, 1, 10, 0);
						LocalDateTime updateTime1 = LocalDateTime.of(2024, 1, 2, 10, 0);
						LocalDateTime createTime2 = LocalDateTime.of(2024, 2, 1, 10, 0);
						LocalDateTime updateTime2 = LocalDateTime.of(2024, 2, 2, 10, 0);
						
						List<About> mockAboutList = List.of(
										createAbout(1, "Hello World", "你好世界", "你好世界简", createTime1, updateTime1),
										createAbout(2, "Java Developer", null, null, createTime2, updateTime2)
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(aboutBaseService.queryListByUserId(userId)).thenReturn(mockAboutList);
						
						BaseVo<List<AboutVo>> result = aboutService.getAboutMeForAdmin(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).hasSize(2);
						assertThat(result.getData().get(0).getId()).isEqualTo(1);
						assertThat(result.getData().get(0).getParagraph()).contains("Hello");
						assertThat(result.getData().get(0).getParagraphZhHk()).isEqualTo("你好世界");
						assertThat(result.getData().get(0).getParagraphZhCn()).isEqualTo("你好世界简");
						assertThat(result.getData().get(0).getCreateTime()).isEqualTo(createTime1);
						assertThat(result.getData().get(0).getUpdateTime()).isEqualTo(updateTime1);
						assertThat(result.getData().get(1).getId()).isEqualTo(2);
						assertThat(result.getData().get(1).getParagraph()).isEqualTo("Java Developer");
						
						ArgumentCaptor<Object> cacheValueCaptor = ArgumentCaptor.forClass(Object.class);
						verify(myRedisTemplate, times(1)).get(eq(CacheKeys.about(userId)), any());
						verify(myRedisTemplate, times(1)).set(eq(CacheKeys.about(userId)), cacheValueCaptor.capture(), anyLong(), any());
						assertThat(cacheValueCaptor.getValue()).isInstanceOf(List.class);
						assertThat((List<?>) cacheValueCaptor.getValue()).hasSize(2)
										.allSatisfy(item -> assertThat(item).isInstanceOf(About.class));
						
						verify(aboutBaseService, times(1)).queryListByUserId(userId);
				}
				
				@Test
				void shouldReturnFromCache_whenCacheExists() {
						About cached = createAbout(
										1,
										"Cached Data",
										"快取資料",
										"缓存资料",
										LocalDateTime.of(2024, 1, 1, 10, 0),
										LocalDateTime.of(2024, 1, 2, 10, 0)
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(List.of(cached));
						
						BaseVo<List<AboutVo>> result = aboutService.getAboutMeForAdmin(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).hasSize(1);
						assertThat(result.getData().get(0).getParagraph()).isEqualTo("Cached Data");
						assertThat(result.getData().get(0).getParagraphZhHk()).isEqualTo("快取資料");
						assertThat(result.getData().get(0).getParagraphZhCn()).isEqualTo("缓存资料");
						
						verify(aboutBaseService, never()).queryListByUserId(anyString());
						verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
				}
				
				@Test
				void shouldReturnEmptyList_whenUserNotExists() {
						final String fakeUserId = "fake_id";
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(aboutBaseService.queryListByUserId(fakeUserId)).thenReturn(new ArrayList<>());
						
						BaseVo<List<AboutVo>> result = aboutService.getAboutMeForAdmin(fakeUserId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).isEmpty();
				}
		}
		
		@Nested
		class GetAboutMeForPublic {
				
				@Test
				void shouldReturnFromCache_whenCacheExists() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						About cached = createAbout(
										1,
										"Cached EN",
										"快取繁中",
										"缓存简中",
										LocalDateTime.of(2024, 1, 1, 10, 0),
										LocalDateTime.of(2024, 1, 2, 10, 0)
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(List.of(cached));
						
						BaseVo<List<AboutPublicVo>> result = aboutService.getAboutMeForPublic(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).hasSize(1);
						assertThat(result.getData().get(0).getParagraph()).isEqualTo("Cached EN");
						
						verify(aboutBaseService, never()).queryListByUserId(anyString());
						verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
				}
				
				@Test
				void shouldSelectZhHk_whenLocaleIsZhHkAndTranslationExists() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
						About about = createAbout(1, "Hello", "你好繁中", "你好简中", null, null);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(aboutBaseService.queryListByUserId(userId)).thenReturn(List.of(about));
						
						BaseVo<List<AboutPublicVo>> result = aboutService.getAboutMeForPublic(userId);
						
						assertThat(result.getData().get(0).getParagraph()).isEqualTo("你好繁中");
						verify(myRedisTemplate).set(eq(CacheKeys.about(userId)), any(), anyLong(), any());
				}
				
				@Test
				void shouldSelectZhCn_whenLocaleIsZhCnAndTranslationExists() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_CN);
						About about = createAbout(1, "Hello", "你好繁中", "你好简中", null, null);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(aboutBaseService.queryListByUserId(userId)).thenReturn(List.of(about));
						
						BaseVo<List<AboutPublicVo>> result = aboutService.getAboutMeForPublic(userId);
						
						assertThat(result.getData().get(0).getParagraph()).isEqualTo("你好简中");
				}
				
				@Test
				void shouldFallbackToDefaultParagraph_whenZhHkTranslationMissing() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
						About about = createAbout(1, "Hello", null, "你好简中", null, null);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(aboutBaseService.queryListByUserId(userId)).thenReturn(List.of(about));
						
						BaseVo<List<AboutPublicVo>> result = aboutService.getAboutMeForPublic(userId);
						
						assertThat(result.getData().get(0).getParagraph()).isEqualTo("Hello");
				}
				
				@Test
				void shouldFallbackToDefaultParagraph_whenZhCnTranslationBlank() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_CN);
						About about = createAbout(1, "Hello", "你好繁中", "  ", null, null);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(aboutBaseService.queryListByUserId(userId)).thenReturn(List.of(about));
						
						BaseVo<List<AboutPublicVo>> result = aboutService.getAboutMeForPublic(userId);
						
						assertThat(result.getData().get(0).getParagraph()).isEqualTo("Hello");
				}
				
				@Test
				void shouldUseDefaultParagraph_whenLocaleIsEn() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						About about = createAbout(1, "Hello", "你好繁中", "你好简中", null, null);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(aboutBaseService.queryListByUserId(userId)).thenReturn(List.of(about));
						
						BaseVo<List<AboutPublicVo>> result = aboutService.getAboutMeForPublic(userId);
						
						assertThat(result.getData().get(0).getParagraph()).isEqualTo("Hello");
						assertThat(result.getData().get(0).getId()).isEqualTo(1);
				}
				
				@Test
				void shouldReturnEmptyList_whenUserHasNoAbout() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(aboutBaseService.queryListByUserId(userId)).thenReturn(List.of());
						
						BaseVo<List<AboutPublicVo>> result = aboutService.getAboutMeForPublic(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).isEmpty();
				}
		}
		
		@Nested
		class EditAbout {
				
				@Test
				void shouldUpdateSuccessfully_whenValidInput() {
						Integer aboutId = 1;
						AboutDto aboutDto = new AboutDto("Updated Paragraph", "更新繁中", "更新简中");
						
						when(aboutBaseService.updateByUserIdAndPK(
										aboutId, userId, "Updated Paragraph", "更新繁中", "更新简中"
						)).thenReturn(true);
						
						BaseVo<Void> result = aboutService.editAbout(aboutId, aboutDto, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						verify(myRedisTemplate, times(1)).delete(CacheKeys.about(userId));
				}
				
				@Test
				void shouldThrowException_whenInputEmpty() {
						AboutDto aboutDto = new AboutDto("", null, null);
						
						assertThatThrownBy(() -> aboutService.editAbout(1, aboutDto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(aboutBaseService, never()).updateByUserIdAndPK(anyInt(), anyString(), any(), any(), any());
				}
				
				@Test
				void shouldThrowException_whenContentUnchanged() {
						AboutDto aboutDto = new AboutDto("Same Paragraph", null, null);
						
						when(aboutBaseService.updateByUserIdAndPK(anyInt(), anyString(), any(), any(), any()))
										.thenReturn(false);
						
						assertThatThrownBy(() -> aboutService.editAbout(1, aboutDto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.CONTENT_UNCHANGED.getCode());
						
						verify(myRedisTemplate, never()).delete(anyString());
				}
				
				@Test
				void shouldDeleteCorrectCacheKey() {
						Integer aboutId = 1;
						AboutDto aboutDto = new AboutDto("Updated Paragraph", null, null);
						when(aboutBaseService.updateByUserIdAndPK(anyInt(), anyString(), any(), any(), any()))
										.thenReturn(true);
						
						aboutService.editAbout(aboutId, aboutDto, userId);
						
						ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
						verify(myRedisTemplate).delete(keyCaptor.capture());
						assertThat(keyCaptor.getValue()).isEqualTo(CacheKeys.about(userId));
				}
		}
		
		@Nested
		class DeleteAbout {
				
				@Test
				void shouldDeleteSuccessfully_whenRecordExists() {
						when(aboutBaseService.deleteByUserIdAndPK(1, userId)).thenReturn(true);
						
						BaseVo<Void> result = aboutService.deleteAbout(1, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						verify(myRedisTemplate, times(1)).delete(CacheKeys.about(userId));
				}
				
				@Test
				void shouldThrowException_whenRecordNotExists() {
						when(aboutBaseService.deleteByUserIdAndPK(999, userId)).thenReturn(false);
						
						assertThatThrownBy(() -> aboutService.deleteAbout(999, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.RESOURCE_NOT_FOUND.getCode());
						
						verify(myRedisTemplate, never()).delete(anyString());
				}
		}
		
		@Nested
		class AddAbout {
				
				@Test
				void shouldAddSuccessfully_whenValidInput() {
						AboutDto aboutDto = new AboutDto("Add Paragraph", "新增繁中", "新增简中");
						
						when(aboutBaseService.insert(any(About.class))).thenReturn(true);
						
						BaseVo<Void> result = aboutService.addAbout(aboutDto, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						
						ArgumentCaptor<About> aboutCaptor = ArgumentCaptor.forClass(About.class);
						verify(aboutBaseService).insert(aboutCaptor.capture());
						assertThat(aboutCaptor.getValue().getParagraph()).isEqualTo("Add Paragraph");
						assertThat(aboutCaptor.getValue().getParagraphZhHk()).isEqualTo("新增繁中");
						assertThat(aboutCaptor.getValue().getParagraphZhCn()).isEqualTo("新增简中");
						assertThat(aboutCaptor.getValue().getUserId()).isEqualTo(userId);
						
						verify(myRedisTemplate, times(1)).delete(CacheKeys.about(userId));
				}
				
				@Test
				void shouldThrowException_whenParagraphEmpty() {
						AboutDto aboutDto = new AboutDto("", null, null);
						
						assertThatThrownBy(() -> aboutService.addAbout(aboutDto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(aboutBaseService, never()).insert(any(About.class));
				}
				
				@Test
				void shouldThrowException_whenInsertFails() {
						AboutDto aboutDto = new AboutDto("Add Paragraph", null, null);
						
						when(aboutBaseService.insert(any(About.class))).thenReturn(false);
						
						assertThatThrownBy(() -> aboutService.addAbout(aboutDto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.CREATE_FAILED.getCode());
						
						verify(myRedisTemplate, never()).delete(anyString());
				}
		}
}
