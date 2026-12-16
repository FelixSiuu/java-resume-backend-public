package com.felixsiu.resume.service;

import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.i18n.SupportedLocale;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.dto.EduDto;
import com.felixsiu.resume.model.entity.Education;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.model.vo.EducationPublicVo;
import com.felixsiu.resume.model.vo.EducationVo;
import com.felixsiu.resume.service.education.EducationBaseService;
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

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EducationServiceTest {
		
		@Mock
		private EducationBaseService educationBaseService;
		
		@Mock
		private MyRedisTemplate myRedisTemplate;
		
		@InjectMocks
		private EducationService educationService;
		
		private final String userId = "test-user-123";
		
		@AfterEach
		void clearLocale() {
				LocaleContextHolder.resetLocaleContext();
		}
		
		private Education createEducation(
						Integer id,
						String startDate,
						String endDate,
						String institution,
						String institutionZhHk,
						String institutionZhCn,
						String degree,
						String degreeZhHk,
						String degreeZhCn,
						String major,
						String majorZhHk,
						String majorZhCn,
						String location,
						String locationZhHk,
						String locationZhCn
		) {
				Education education = new Education();
				education.setId(id);
				education.setUserId(userId);
				education.setStartDate(startDate);
				education.setEndDate(endDate);
				education.setInstitution(institution);
				education.setInstitutionZhHk(institutionZhHk);
				education.setInstitutionZhCn(institutionZhCn);
				education.setDegree(degree);
				education.setDegreeZhHk(degreeZhHk);
				education.setDegreeZhCn(degreeZhCn);
				education.setMajor(major);
				education.setMajorZhHk(majorZhHk);
				education.setMajorZhCn(majorZhCn);
				education.setLocation(location);
				education.setLocationZhHk(locationZhHk);
				education.setLocationZhCn(locationZhCn);
				return education;
		}
		
		private EduDto createEduDto(
						String startDate,
						String endDate,
						String institution,
						String degree,
						String major,
						String location
		) {
				return new EduDto(
								startDate, endDate,
								institution, null, null,
								degree, null, null,
								major, null, null,
								location, null, null
				);
		}
		
		@Nested
		class GetEducationForAdmin {
				
				@Test
				void shouldReturnEducationList_whenUserExists() {
						List<Education> mockList = List.of(
										createEducation(
														1, "2020-09", "2024-09",
														"NUS", "新加坡國立大學", "新加坡国立大学",
														"Bachelor", "學士", "学士",
														"marketing", "市場學", "市场学",
														"Singapore", "新加坡", "新加坡"
										)
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(educationBaseService.queryListByUserId(userId)).thenReturn(mockList);
						
						BaseVo<List<EducationVo>> result = educationService.getEducationForAdmin(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).hasSize(1);
						EducationVo vo = result.getData().get(0);
						assertThat(vo.getId()).isEqualTo(1);
						assertThat(vo.getMajor()).isEqualTo("marketing");
						assertThat(vo.getMajorZhHk()).isEqualTo("市場學");
						assertThat(vo.getMajorZhCn()).isEqualTo("市场学");
						assertThat(vo.getStartDate()).isEqualTo("2020-09");
						assertThat(vo.getEndDate()).isEqualTo("2024-09");
						assertThat(vo.getInstitution()).isEqualTo("NUS");
						assertThat(vo.getInstitutionZhHk()).isEqualTo("新加坡國立大學");
						assertThat(vo.getDegree()).isEqualTo("Bachelor");
						assertThat(vo.getLocation()).isEqualTo("Singapore");
						
						ArgumentCaptor<Object> cacheValueCaptor = ArgumentCaptor.forClass(Object.class);
						verify(myRedisTemplate).get(eq(CacheKeys.education(userId)), any());
						verify(myRedisTemplate).set(eq(CacheKeys.education(userId)), cacheValueCaptor.capture(), anyLong(), any());
						assertThat(cacheValueCaptor.getValue()).isInstanceOf(List.class);
						assertThat((List<?>) cacheValueCaptor.getValue()).hasSize(1)
										.allSatisfy(item -> assertThat(item).isInstanceOf(Education.class));
						verify(educationBaseService).queryListByUserId(userId);
				}
				
				@Test
				void shouldReturnFromCache_whenCacheExists() {
						Education cached = createEducation(
										1, "2020-09", "2024-09",
										"Cached University", "快取大學", "缓存大学",
										"Bachelor", null, null,
										"Cached Major", "快取主修", "缓存主修",
										"Singapore", null, null
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(List.of(cached));
						
						BaseVo<List<EducationVo>> result = educationService.getEducationForAdmin(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).hasSize(1);
						assertThat(result.getData().get(0).getMajor()).isEqualTo("Cached Major");
						assertThat(result.getData().get(0).getMajorZhHk()).isEqualTo("快取主修");
						assertThat(result.getData().get(0).getInstitution()).isEqualTo("Cached University");
						
						verify(educationBaseService, never()).queryListByUserId(anyString());
						verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
				}
				
				@Test
				void shouldReturnEmptyList_whenUserNotExists() {
						final String fakeUserId = "fake_id";
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(educationBaseService.queryListByUserId(fakeUserId)).thenReturn(new ArrayList<>());
						
						BaseVo<List<EducationVo>> result = educationService.getEducationForAdmin(fakeUserId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).isEmpty();
				}
		}
		
		@Nested
		class GetEducationForPublic {
				
				@Test
				void shouldReturnFromCache_whenCacheExists() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						Education cached = createEducation(
										1, "2020-09", "2024-09",
										"NUS", "新加坡國立大學", "新加坡国立大学",
										"Bachelor", "學士", "学士",
										"marketing", "市場學", "市场学",
										"Singapore", "新加坡", "新加坡"
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(List.of(cached));
						
						BaseVo<List<EducationPublicVo>> result = educationService.getEducationForPublic(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).hasSize(1);
						assertThat(result.getData().get(0).getInstitution()).isEqualTo("NUS");
						assertThat(result.getData().get(0).getMajor()).isEqualTo("marketing");
						
						verify(educationBaseService, never()).queryListByUserId(anyString());
						verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
				}
				
				@Test
				void shouldSelectZhHkFields_whenLocaleIsZhHkAndTranslationsExist() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
						Education education = createEducation(
										1, "2020-09", "2024-09",
										"NUS", "新加坡國立大學", "新加坡国立大学",
										"Bachelor", "學士", "学士",
										"marketing", "市場學", "市场学",
										"Singapore", "新加坡HK", "新加坡CN"
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(educationBaseService.queryListByUserId(userId)).thenReturn(List.of(education));
						
						EducationPublicVo vo = educationService.getEducationForPublic(userId).getData().get(0);
						
						assertThat(vo.getInstitution()).isEqualTo("新加坡國立大學");
						assertThat(vo.getDegree()).isEqualTo("學士");
						assertThat(vo.getMajor()).isEqualTo("市場學");
						assertThat(vo.getLocation()).isEqualTo("新加坡HK");
						verify(myRedisTemplate).set(eq(CacheKeys.education(userId)), any(), anyLong(), any());
				}
				
				@Test
				void shouldSelectZhCnFields_whenLocaleIsZhCnAndTranslationsExist() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_CN);
						Education education = createEducation(
										1, "2020-09", "2024-09",
										"NUS", "新加坡國立大學", "新加坡国立大学",
										"Bachelor", "學士", "学士",
										"marketing", "市場學", "市场学",
										"Singapore", "新加坡HK", "新加坡CN"
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(educationBaseService.queryListByUserId(userId)).thenReturn(List.of(education));
						
						EducationPublicVo vo = educationService.getEducationForPublic(userId).getData().get(0);
						
						assertThat(vo.getInstitution()).isEqualTo("新加坡国立大学");
						assertThat(vo.getDegree()).isEqualTo("学士");
						assertThat(vo.getMajor()).isEqualTo("市场学");
						assertThat(vo.getLocation()).isEqualTo("新加坡CN");
				}
				
				@Test
				void shouldFallbackPerField_whenSomeTranslationsMissing() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
						Education education = createEducation(
										1, "2020-09", "2024-09",
										"NUS", null, "新加坡国立大学",
										"Bachelor", "學士", "学士",
										"marketing", "  ", "市场学",
										"Singapore", "新加坡HK", null
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(educationBaseService.queryListByUserId(userId)).thenReturn(List.of(education));
						
						EducationPublicVo vo = educationService.getEducationForPublic(userId).getData().get(0);
						
						assertThat(vo.getInstitution()).isEqualTo("NUS");
						assertThat(vo.getDegree()).isEqualTo("學士");
						assertThat(vo.getMajor()).isEqualTo("marketing");
						assertThat(vo.getLocation()).isEqualTo("新加坡HK");
				}
				
				@Test
				void shouldUseDefaultFields_whenLocaleIsEn() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						Education education = createEducation(
										1, "2020-09", "2024-09",
										"NUS", "新加坡國立大學", "新加坡国立大学",
										"Bachelor", "學士", "学士",
										"marketing", "市場學", "市场学",
										"Singapore", "新加坡HK", "新加坡CN"
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(educationBaseService.queryListByUserId(userId)).thenReturn(List.of(education));
						
						EducationPublicVo vo = educationService.getEducationForPublic(userId).getData().get(0);
						
						assertThat(vo.getId()).isEqualTo(1);
						assertThat(vo.getInstitution()).isEqualTo("NUS");
						assertThat(vo.getDegree()).isEqualTo("Bachelor");
						assertThat(vo.getMajor()).isEqualTo("marketing");
						assertThat(vo.getLocation()).isEqualTo("Singapore");
				}
				
				@Test
				void shouldReturnEmptyList_whenUserHasNoEducation() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(educationBaseService.queryListByUserId(userId)).thenReturn(List.of());
						
						BaseVo<List<EducationPublicVo>> result = educationService.getEducationForPublic(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).isEmpty();
				}
		}
		
		@Nested
		class EditEducation {
				
				@Test
				void shouldSuccess_whenValid() {
						Integer eduId = 1;
						EduDto dto = new EduDto(
										"2024-09-01",
										"2026-06-30",
										"Updated University", "更新大學", "更新大学",
										"Bachelor of Computing", "計算機學士", "计算机学士",
										"Updated Major", "更新主修", "更新主修简",
										"Updated Location", "更新地點", "更新地点"
						);
						
						when(educationBaseService.updateByUserIdAndPK(
										eduId, userId,
										"2024-09-01", "2026-06-30",
										"Updated University", "更新大學", "更新大学",
										"Updated Major", "更新主修", "更新主修简",
										"Updated Location", "更新地點", "更新地点",
										"Bachelor of Computing", "計算機學士", "计算机学士"
						)).thenReturn(true);
						
						BaseVo<Void> result = educationService.editEducation(eduId, dto, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						verify(myRedisTemplate).delete(CacheKeys.education(userId));
				}
				
				@Test
				void shouldThrowException_whenContentUnchanged() {
						EduDto dto = createEduDto(
										"2024-09-01", "2026-06-30",
										"University", "Bachelor", "Major", "Location"
						);
						
						when(educationBaseService.updateByUserIdAndPK(
										anyInt(), anyString(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()
						)).thenReturn(false);
						
						assertThatThrownBy(() -> educationService.editEducation(1, dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.CONTENT_UNCHANGED.getCode());
						
						verify(myRedisTemplate, never()).delete(anyString());
				}
		}
		
		@Nested
		class AddEducation {
				
				@Test
				void shouldSuccess_whenAllFieldsValid() {
						EduDto dto = createEduDto(
										"2024-09-01",
										"2026-06-30",
										"National University of Singapore",
										"Bachelor of Computing",
										"Computer Science",
										"Singapore"
						);
						
						when(educationBaseService.insert(any(Education.class))).thenReturn(true);
						
						BaseVo<Void> result = educationService.addEducation(dto, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						
						ArgumentCaptor<Education> captor = ArgumentCaptor.forClass(Education.class);
						verify(educationBaseService).insert(captor.capture());
						assertThat(captor.getValue().getUserId()).isEqualTo(userId);
						assertThat(captor.getValue().getInstitution()).isEqualTo("National University of Singapore");
						verify(myRedisTemplate).delete(CacheKeys.education(userId));
				}
				
				@Test
				void shouldThrowException_whenStartDateIsEmpty() {
						EduDto dto = createEduDto(
										"",
										"2026-06-30",
										"National University of Singapore",
										"Bachelor of Computing",
										"Computer Science",
										"Singapore"
						);
						
						assertThatThrownBy(() -> educationService.addEducation(dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(educationBaseService, never()).insert(any(Education.class));
				}
				
				@Test
				void shouldSuccess_whenDegreeIsEmptyString() {
						EduDto dto = createEduDto(
										"2024-09-01",
										"2026-06-30",
										"National University of Singapore",
										"",
										"Computer Science",
										"Singapore"
						);
						
						when(educationBaseService.insert(any(Education.class))).thenReturn(true);
						
						BaseVo<Void> result = educationService.addEducation(dto, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
				}
				
				@Test
				void shouldSuccess_whenEndDateBeforeStartDate() {
						EduDto dto = createEduDto(
										"2026-09-01",
										"2024-06-30",
										"National University of Singapore",
										"Bachelor of Computing",
										"Computer Science",
										"Singapore"
						);
						
						when(educationBaseService.insert(any(Education.class))).thenReturn(true);
						
						BaseVo<Void> result = educationService.addEducation(dto, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
				}
				
				@Test
				void shouldThrowException_whenInsertFails() {
						EduDto dto = createEduDto(
										"2024-09-01",
										"2026-06-30",
										"National University of Singapore",
										"Bachelor of Computing",
										"Computer Science",
										"Singapore"
						);
						
						when(educationBaseService.insert(any(Education.class))).thenReturn(false);
						
						assertThatThrownBy(() -> educationService.addEducation(dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.CREATE_FAILED.getCode());
						
						verify(myRedisTemplate, never()).delete(anyString());
				}
		}
		
		@Nested
		class DeleteEducation {
				
				@Test
				void shouldSuccess_whenExists() {
						when(educationBaseService.deleteByUserIdAndPK(1, userId)).thenReturn(true);
						
						BaseVo<Void> result = educationService.deleteEducation(1, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						verify(myRedisTemplate).delete(CacheKeys.education(userId));
				}
				
				@Test
				void shouldThrowException_whenNotExists() {
						when(educationBaseService.deleteByUserIdAndPK(999, userId)).thenReturn(false);
						
						assertThatThrownBy(() -> educationService.deleteEducation(999, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.RESOURCE_NOT_FOUND.getCode());
						
						verify(myRedisTemplate, never()).delete(anyString());
				}
		}
}
