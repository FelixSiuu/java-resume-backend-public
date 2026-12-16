package com.felixsiu.resume.service;

import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.i18n.SupportedLocale;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.dto.SkillDto;
import com.felixsiu.resume.model.entity.CoreSkills;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.model.vo.CoreSkillPublicVo;
import com.felixsiu.resume.model.vo.CoreSkillVo;
import com.felixsiu.resume.service.coreskills.CoreSkillsBaseService;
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
class CoreSkillsServiceTest {
		
		@Mock
		private CoreSkillsBaseService coreSkillsBaseService;
		
		@Mock
		private MyRedisTemplate myRedisTemplate;
		
		@InjectMocks
		private CoreSkillsService coreSkillsService;
		
		private final String userId = "test-user-123";
		
		@AfterEach
		void clearLocale() {
				LocaleContextHolder.resetLocaleContext();
		}
		
		private CoreSkills createSkill(
						Integer id,
						String summary,
						String summaryZhHk,
						String summaryZhCn,
						String details,
						String detailsZhHk,
						String detailsZhCn,
						LocalDateTime createTime,
						LocalDateTime updateTime
		) {
				CoreSkills skill = new CoreSkills();
				skill.setId(id);
				skill.setUserId(userId);
				skill.setSummary(summary);
				skill.setSummaryZhHk(summaryZhHk);
				skill.setSummaryZhCn(summaryZhCn);
				skill.setDetails(details);
				skill.setDetailsZhHk(detailsZhHk);
				skill.setDetailsZhCn(detailsZhCn);
				skill.setCreateTime(createTime);
				skill.setUpdateTime(updateTime);
				return skill;
		}
		
		private SkillDto createSkillDto(String summary, String details) {
				return new SkillDto(summary, null, null, details, null, null);
		}
		
		@Nested
		class GetCoreSkillsForAdmin {
				
				@Test
				void shouldReturnFromCache_whenCacheExists() {
						LocalDateTime createTime = LocalDateTime.of(2024, 1, 1, 10, 0);
						LocalDateTime updateTime = LocalDateTime.of(2024, 1, 2, 10, 0);
						List<CoreSkills> mockCachedList = List.of(
										createSkill(1, "Frontend", "前端", "前端简", "React, TypeScript", "React、TypeScript", "React、TypeScript", createTime, updateTime),
										createSkill(2, "Backend", null, null, "Java, Spring Boot", null, null, createTime, updateTime)
						);
						String cacheKey = CacheKeys.skills(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(mockCachedList);
						
						BaseVo<List<CoreSkillVo>> result = coreSkillsService.getCoreSkillsForAdmin(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).hasSize(2);
						assertThat(result.getData().get(0).getSummary()).isEqualTo("Frontend");
						assertThat(result.getData().get(0).getSummaryZhHk()).isEqualTo("前端");
						assertThat(result.getData().get(0).getDetails()).isEqualTo("React, TypeScript");
						assertThat(result.getData().get(0).getDetailsZhHk()).isEqualTo("React、TypeScript");
						
						verify(myRedisTemplate).get(eq(cacheKey), any());
						verify(coreSkillsBaseService, never()).queryListByUserId(anyString());
						verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
				}
				
				@Test
				void shouldQueryDatabase_whenCacheMiss() {
						LocalDateTime createTime1 = LocalDateTime.of(2024, 1, 1, 10, 0);
						LocalDateTime updateTime1 = LocalDateTime.of(2024, 1, 2, 10, 0);
						LocalDateTime createTime2 = LocalDateTime.of(2024, 2, 1, 10, 0);
						LocalDateTime updateTime2 = LocalDateTime.of(2024, 2, 2, 10, 0);
						List<CoreSkills> mockDbList = List.of(
										createSkill(1, "Frontend", "前端", "前端简", "React, TypeScript", "React、TypeScript", "React、TypeScript", createTime1, updateTime1),
										createSkill(2, "Backend", null, null, "Java, Spring Boot", null, null, createTime2, updateTime2)
						);
						String cacheKey = CacheKeys.skills(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(null);
						when(coreSkillsBaseService.queryListByUserId(userId)).thenReturn(mockDbList);
						
						BaseVo<List<CoreSkillVo>> result = coreSkillsService.getCoreSkillsForAdmin(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).hasSize(2);
						assertThat(result.getData().get(0).getId()).isEqualTo(1);
						assertThat(result.getData().get(0).getSummary()).isEqualTo("Frontend");
						assertThat(result.getData().get(0).getSummaryZhCn()).isEqualTo("前端简");
						assertThat(result.getData().get(0).getDetails()).isEqualTo("React, TypeScript");
						assertThat(result.getData().get(0).getCreateTime()).isEqualTo(createTime1);
						assertThat(result.getData().get(0).getUpdateTime()).isEqualTo(updateTime1);
						assertThat(result.getData().get(1).getId()).isEqualTo(2);
						assertThat(result.getData().get(1).getSummary()).isEqualTo("Backend");
						
						ArgumentCaptor<Object> cacheValueCaptor = ArgumentCaptor.forClass(Object.class);
						verify(coreSkillsBaseService).queryListByUserId(userId);
						verify(myRedisTemplate).set(eq(cacheKey), cacheValueCaptor.capture(), anyLong(), any());
						assertThat(cacheValueCaptor.getValue()).isInstanceOf(List.class);
						assertThat((List<?>) cacheValueCaptor.getValue()).hasSize(2)
										.allSatisfy(item -> assertThat(item).isInstanceOf(CoreSkills.class));
				}
				
				@Test
				void shouldReturnEmptyList_whenUserHasNoSkills() {
						String cacheKey = CacheKeys.skills(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(null);
						when(coreSkillsBaseService.queryListByUserId(userId)).thenReturn(new ArrayList<>());
						
						BaseVo<List<CoreSkillVo>> result = coreSkillsService.getCoreSkillsForAdmin(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).isEmpty();
						
						verify(myRedisTemplate).set(eq(cacheKey), any(List.class), anyLong(), any());
				}
		}
		
		@Nested
		class GetCoreSkillsForPublic {
				
				@Test
				void shouldReturnFromCache_whenCacheExists() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						CoreSkills cached = createSkill(
										1, "Frontend", "前端", "前端简",
										"React", "React繁", "React简",
										LocalDateTime.of(2024, 1, 1, 10, 0),
										LocalDateTime.of(2024, 1, 2, 10, 0)
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(List.of(cached));
						
						BaseVo<List<CoreSkillPublicVo>> result = coreSkillsService.getCoreSkillsForPublic(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).hasSize(1);
						assertThat(result.getData().get(0).getSummary()).isEqualTo("Frontend");
						assertThat(result.getData().get(0).getDetails()).isEqualTo("React");
						
						verify(coreSkillsBaseService, never()).queryListByUserId(anyString());
						verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
				}
				
				@Test
				void shouldSelectZhHkFields_whenLocaleIsZhHkAndTranslationsExist() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
						CoreSkills skill = createSkill(
										1, "Frontend", "前端", "前端简",
										"React", "React繁", "React简",
										null, null
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(coreSkillsBaseService.queryListByUserId(userId)).thenReturn(List.of(skill));
						
						CoreSkillPublicVo vo = coreSkillsService.getCoreSkillsForPublic(userId).getData().get(0);
						
						assertThat(vo.getSummary()).isEqualTo("前端");
						assertThat(vo.getDetails()).isEqualTo("React繁");
						verify(myRedisTemplate).set(eq(CacheKeys.skills(userId)), any(), anyLong(), any());
				}
				
				@Test
				void shouldSelectZhCnFields_whenLocaleIsZhCnAndTranslationsExist() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_CN);
						CoreSkills skill = createSkill(
										1, "Frontend", "前端", "前端简",
										"React", "React繁", "React简",
										null, null
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(coreSkillsBaseService.queryListByUserId(userId)).thenReturn(List.of(skill));
						
						CoreSkillPublicVo vo = coreSkillsService.getCoreSkillsForPublic(userId).getData().get(0);
						
						assertThat(vo.getSummary()).isEqualTo("前端简");
						assertThat(vo.getDetails()).isEqualTo("React简");
				}
				
				@Test
				void shouldFallbackPerField_whenSomeTranslationsMissing() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
						CoreSkills skill = createSkill(
										1, "Frontend", null, "前端简",
										"React", "  ", "React简",
										null, null
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(coreSkillsBaseService.queryListByUserId(userId)).thenReturn(List.of(skill));
						
						CoreSkillPublicVo vo = coreSkillsService.getCoreSkillsForPublic(userId).getData().get(0);
						
						assertThat(vo.getSummary()).isEqualTo("Frontend");
						assertThat(vo.getDetails()).isEqualTo("React");
				}
				
				@Test
				void shouldUseDefaultFields_whenLocaleIsEn() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						CoreSkills skill = createSkill(
										1, "Frontend", "前端", "前端简",
										"React", "React繁", "React简",
										LocalDateTime.of(2024, 1, 1, 10, 0),
										LocalDateTime.of(2024, 1, 2, 10, 0)
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(coreSkillsBaseService.queryListByUserId(userId)).thenReturn(List.of(skill));
						
						CoreSkillPublicVo vo = coreSkillsService.getCoreSkillsForPublic(userId).getData().get(0);
						
						assertThat(vo.getId()).isEqualTo(1);
						assertThat(vo.getSummary()).isEqualTo("Frontend");
						assertThat(vo.getDetails()).isEqualTo("React");
						assertThat(vo.getCreateTime()).isEqualTo(LocalDateTime.of(2024, 1, 1, 10, 0));
				}
				
				@Test
				void shouldReturnEmptyList_whenUserHasNoSkills() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(coreSkillsBaseService.queryListByUserId(userId)).thenReturn(List.of());
						
						BaseVo<List<CoreSkillPublicVo>> result = coreSkillsService.getCoreSkillsForPublic(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).isEmpty();
				}
		}
		
		@Nested
		class AddSkill {
				
				@Test
				void shouldSuccess_whenValidInput() {
						SkillDto dto = new SkillDto(
										"Frontend", "前端", "前端简",
										"React, TypeScript, Next.js", "React、TypeScript、Next.js", "React、TypeScript、Next.js"
						);
						
						when(coreSkillsBaseService.insert(any(CoreSkills.class))).thenReturn(true);
						
						BaseVo<Void> result = coreSkillsService.addSkill(dto, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						
						ArgumentCaptor<CoreSkills> captor = ArgumentCaptor.forClass(CoreSkills.class);
						verify(coreSkillsBaseService).insert(captor.capture());
						CoreSkills captured = captor.getValue();
						assertThat(captured.getUserId()).isEqualTo(userId);
						assertThat(captured.getSummary()).isEqualTo("Frontend");
						assertThat(captured.getSummaryZhHk()).isEqualTo("前端");
						assertThat(captured.getDetails()).isEqualTo("React, TypeScript, Next.js");
						assertThat(captured.getDetailsZhCn()).isEqualTo("React、TypeScript、Next.js");
						
						verify(myRedisTemplate).delete(CacheKeys.skills(userId));
				}
				
				@Test
				void shouldThrowException_whenSummaryIsEmpty() {
						SkillDto dto = createSkillDto("", "React, TypeScript");
						
						assertThatThrownBy(() -> coreSkillsService.addSkill(dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(coreSkillsBaseService, never()).insert(any(CoreSkills.class));
						verify(myRedisTemplate, never()).delete(anyString());
				}
				
				@Test
				void shouldThrowException_whenDetailsIsEmpty() {
						SkillDto dto = createSkillDto("Frontend", "");
						
						assertThatThrownBy(() -> coreSkillsService.addSkill(dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(coreSkillsBaseService, never()).insert(any(CoreSkills.class));
						verify(myRedisTemplate, never()).delete(anyString());
				}
				
				@Test
				void shouldThrowException_whenDtoIsNull() {
						assertThatThrownBy(() -> coreSkillsService.addSkill(null, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(coreSkillsBaseService, never()).insert(any(CoreSkills.class));
						verify(myRedisTemplate, never()).delete(anyString());
				}
				
				@Test
				void shouldThrowException_whenInsertFails() {
						SkillDto dto = createSkillDto("Frontend", "React, TypeScript");
						
						when(coreSkillsBaseService.insert(any(CoreSkills.class))).thenReturn(false);
						
						assertThatThrownBy(() -> coreSkillsService.addSkill(dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.CREATE_FAILED.getCode());
						
						verify(coreSkillsBaseService).insert(any(CoreSkills.class));
						verify(myRedisTemplate, never()).delete(anyString());
				}
		}
		
		@Nested
		class EditSkill {
				
				@Test
				void shouldSuccess_whenValidInput() {
						Integer skillId = 1;
						SkillDto dto = new SkillDto(
										"Updated Frontend", "更新前端", "更新前端简",
										"React, TypeScript, Next.js, Tailwind", "更新詳情", "更新详情"
						);
						
						when(coreSkillsBaseService.updateByUserIdAndPK(
										skillId, userId,
										"Updated Frontend", "更新前端", "更新前端简",
										"React, TypeScript, Next.js, Tailwind", "更新詳情", "更新详情"
						)).thenReturn(true);
						
						BaseVo<Void> result = coreSkillsService.editSkill(skillId, dto, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						verify(myRedisTemplate).delete(CacheKeys.skills(userId));
				}
				
				@Test
				void shouldThrowException_whenSummaryIsEmpty() {
						Integer skillId = 1;
						SkillDto dto = createSkillDto("", "React, TypeScript");
						
						assertThatThrownBy(() -> coreSkillsService.editSkill(skillId, dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(coreSkillsBaseService, never()).updateByUserIdAndPK(anyInt(), anyString(), any(), any(), any(), any(), any(), any());
						verify(myRedisTemplate, never()).delete(anyString());
				}
				
				@Test
				void shouldThrowException_whenDetailsIsEmpty() {
						Integer skillId = 1;
						SkillDto dto = createSkillDto("Frontend", "");
						
						assertThatThrownBy(() -> coreSkillsService.editSkill(skillId, dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(coreSkillsBaseService, never()).updateByUserIdAndPK(anyInt(), anyString(), any(), any(), any(), any(), any(), any());
						verify(myRedisTemplate, never()).delete(anyString());
				}
				
				@Test
				void shouldThrowException_whenUpdateFails() {
						Integer skillId = 1;
						SkillDto dto = createSkillDto("Updated Frontend", "React, TypeScript");
						
						when(coreSkillsBaseService.updateByUserIdAndPK(anyInt(), anyString(), any(), any(), any(), any(), any(), any()))
										.thenReturn(false);
						
						assertThatThrownBy(() -> coreSkillsService.editSkill(skillId, dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.CONTENT_UNCHANGED.getCode());
						
						verify(myRedisTemplate, never()).delete(anyString());
				}
		}
		
		@Nested
		class DeleteSkill {
				
				@Test
				void shouldSuccess_whenSkillExists() {
						Integer skillId = 1;
						
						when(coreSkillsBaseService.deleteByUserIdAndPK(skillId, userId)).thenReturn(true);
						
						BaseVo<Void> result = coreSkillsService.deleteSkill(skillId, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						verify(myRedisTemplate).delete(CacheKeys.skills(userId));
				}
				
				@Test
				void shouldThrowException_whenSkillNotFound() {
						Integer skillId = 999;
						
						when(coreSkillsBaseService.deleteByUserIdAndPK(skillId, userId)).thenReturn(false);
						
						assertThatThrownBy(() -> coreSkillsService.deleteSkill(skillId, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.RESOURCE_NOT_FOUND.getCode());
						
						verify(myRedisTemplate, never()).delete(anyString());
				}
		}
}
