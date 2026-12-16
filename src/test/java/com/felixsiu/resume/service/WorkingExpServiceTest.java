package com.felixsiu.resume.service;

import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.i18n.SupportedLocale;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.dto.KeyRespDto;
import com.felixsiu.resume.model.dto.WorkingExpDto;
import com.felixsiu.resume.model.entity.KeyResponsibilities;
import com.felixsiu.resume.model.entity.WorkingExperience;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.model.vo.KeyResponsibilitiesPublicVo;
import com.felixsiu.resume.model.vo.KeyResponsibilitiesVo;
import com.felixsiu.resume.model.vo.WorkingExperiencePublicVo;
import com.felixsiu.resume.model.vo.WorkingExperienceVo;
import com.felixsiu.resume.service.workingexperience.KeyResponsibilityService;
import com.felixsiu.resume.service.workingexperience.WorkingExperienceBaseService;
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
class WorkingExpServiceTest {
		
		@Mock
		private WorkingExperienceBaseService workingExperienceBaseService;
		
		@Mock
		private KeyResponsibilityService keyResponsibilityService;
		
		@Mock
		private MyRedisTemplate myRedisTemplate;
		
		@InjectMocks
		private WorkingExpService workingExpService;
		
		private final String userId = "test-user-123";
		
		@AfterEach
		void clearLocale() {
				LocaleContextHolder.resetLocaleContext();
		}
		
		private WorkingExperience createWorkingExperience(
						Integer id,
						String startDate,
						String endDate,
						String jobTitle,
						String jobTitleZhHk,
						String jobTitleZhCn,
						String company,
						String companyZhHk,
						String companyZhCn,
						String location,
						String locationZhHk,
						String locationZhCn
		) {
				WorkingExperience we = new WorkingExperience();
				we.setId(id);
				we.setUserId(userId);
				we.setStartDate(startDate);
				we.setEndDate(endDate);
				we.setJobTitle(jobTitle);
				we.setJobTitleZhHk(jobTitleZhHk);
				we.setJobTitleZhCn(jobTitleZhCn);
				we.setCompany(company);
				we.setCompanyZhHk(companyZhHk);
				we.setCompanyZhCn(companyZhCn);
				we.setLocation(location);
				we.setLocationZhHk(locationZhHk);
				we.setLocationZhCn(locationZhCn);
				we.setCreateTime(LocalDateTime.of(2024, 1, 1, 10, 0));
				we.setUpdateTime(LocalDateTime.of(2024, 1, 2, 10, 0));
				return we;
		}
		
		private KeyResponsibilities createKeyResponsibility(
						Integer id,
						Integer workingId,
						String title,
						String titleZhHk,
						String titleZhCn,
						String responsibility,
						String responsibilityZhHk,
						String responsibilityZhCn
		) {
				KeyResponsibilities kr = new KeyResponsibilities();
				kr.setId(id);
				kr.setUserId(userId);
				kr.setWorkingId(workingId);
				kr.setTitle(title);
				kr.setTitleZhHk(titleZhHk);
				kr.setTitleZhCn(titleZhCn);
				kr.setResponsibility(responsibility);
				kr.setResponsibilityZhHk(responsibilityZhHk);
				kr.setResponsibilityZhCn(responsibilityZhCn);
				return kr;
		}
		
		private WorkingExperienceVo createCachedVo(
						Integer id,
						String jobTitle,
						String jobTitleZhHk,
						String jobTitleZhCn,
						String company,
						String companyZhHk,
						String companyZhCn,
						String location,
						String locationZhHk,
						String locationZhCn,
						List<KeyResponsibilitiesVo> keyResponsibilities
		) {
				WorkingExperienceVo vo = new WorkingExperienceVo();
				vo.setId(id);
				vo.setStartDate("2023-05");
				vo.setEndDate(null);
				vo.setJobTitle(jobTitle);
				vo.setJobTitleZhHk(jobTitleZhHk);
				vo.setJobTitleZhCn(jobTitleZhCn);
				vo.setCompany(company);
				vo.setCompanyZhHk(companyZhHk);
				vo.setCompanyZhCn(companyZhCn);
				vo.setLocation(location);
				vo.setLocationZhHk(locationZhHk);
				vo.setLocationZhCn(locationZhCn);
				vo.setCreateTime(LocalDateTime.of(2024, 1, 1, 10, 0));
				vo.setUpdateTime(LocalDateTime.of(2024, 1, 2, 10, 0));
				vo.setKeyResponsibilities(keyResponsibilities);
				return vo;
		}
		
		private KeyResponsibilitiesVo createKeyVo(
						Integer id,
						Integer workingId,
						String title,
						String titleZhHk,
						String titleZhCn,
						String responsibility,
						String responsibilityZhHk,
						String responsibilityZhCn
		) {
				KeyResponsibilitiesVo keyVo = new KeyResponsibilitiesVo();
				keyVo.setId(id);
				keyVo.setWorkingId(workingId);
				keyVo.setTitle(title);
				keyVo.setTitleZhHk(titleZhHk);
				keyVo.setTitleZhCn(titleZhCn);
				keyVo.setResponsibility(responsibility);
				keyVo.setResponsibilityZhHk(responsibilityZhHk);
				keyVo.setResponsibilityZhCn(responsibilityZhCn);
				return keyVo;
		}
		
		private KeyRespDto createKeyRespDto(Integer workingId, String title, String responsibility) {
				return new KeyRespDto(workingId, title, null, null, responsibility, null, null);
		}
		
		private WorkingExpDto createWorkingExpDto(
						String startDate,
						String endDate,
						String jobTitle,
						String company,
						String location,
						List<KeyRespDto> responsibilities
		) {
				return new WorkingExpDto(
								startDate, endDate,
								jobTitle, null, null,
								company, null, null,
								location, null, null,
								responsibilities
				);
		}
		
		@Nested
		class GetWorkingExperiencesForAdmin {
				
				@Test
				void shouldReturnFromCache_whenCacheExists() {
						WorkingExperienceVo cached = createCachedVo(
										1,
										"Frontend Developer", "前端工程師", "前端工程师",
										"Tech Corp", "科技公司", "科技公司简",
										"Hong Kong", "香港", "香港简",
										List.of()
						);
						String cacheKey = CacheKeys.experience(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(List.of(cached));
						
						BaseVo<List<WorkingExperienceVo>> result = workingExpService.getWorkingExperiencesForAdmin(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).hasSize(1);
						assertThat(result.getData().get(0).getJobTitle()).isEqualTo("Frontend Developer");
						assertThat(result.getData().get(0).getJobTitleZhHk()).isEqualTo("前端工程師");
						
						verify(myRedisTemplate).get(eq(cacheKey), any());
						verify(workingExperienceBaseService, never()).queryListByUserId(anyString());
						verify(keyResponsibilityService, never()).queryListByUserId(anyString());
						verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
				}
				
				@Test
				void shouldQueryDatabaseAndGroupResponsibilities_whenCacheMiss() {
						List<WorkingExperience> mockWeList = List.of(
										createWorkingExperience(
														1, "2023-05", null,
														"Frontend Developer", "前端工程師", "前端工程师",
														"Tech Corp", "科技公司", "科技公司简",
														"Hong Kong", "香港", "香港简"
										),
										createWorkingExperience(
														2, "2022-05", "2023-05",
														"Web Developer", null, null,
														"SunnyVision", null, null,
														"Hong Kong", null, null
										)
						);
						List<KeyResponsibilities> mockKrList = List.of(
										createKeyResponsibility(1, 1, "Core Dev", "核心開發", "核心开发", "React development", "React 開發", "React 开发"),
										createKeyResponsibility(2, 1, "UI/UX", null, null, "Figma to code", null, null),
										createKeyResponsibility(3, 2, "Gov Projects", null, null, "WCAG compliance", null, null)
						);
						String cacheKey = CacheKeys.experience(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(null);
						when(workingExperienceBaseService.queryListByUserId(userId)).thenReturn(mockWeList);
						when(keyResponsibilityService.queryListByUserId(userId)).thenReturn(mockKrList);
						
						BaseVo<List<WorkingExperienceVo>> result = workingExpService.getWorkingExperiencesForAdmin(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).hasSize(2);
						assertThat(result.getData().get(0).getJobTitle()).isEqualTo("Frontend Developer");
						assertThat(result.getData().get(0).getJobTitleZhHk()).isEqualTo("前端工程師");
						assertThat(result.getData().get(0).getKeyResponsibilities()).hasSize(2);
						assertThat(result.getData().get(0).getKeyResponsibilities().get(0).getTitleZhHk()).isEqualTo("核心開發");
						assertThat(result.getData().get(1).getKeyResponsibilities()).hasSize(1);
						
						ArgumentCaptor<Object> cacheValueCaptor = ArgumentCaptor.forClass(Object.class);
						verify(workingExperienceBaseService).queryListByUserId(userId);
						verify(keyResponsibilityService).queryListByUserId(userId);
						verify(myRedisTemplate).set(eq(cacheKey), cacheValueCaptor.capture(), anyLong(), any());
						assertThat(cacheValueCaptor.getValue()).isInstanceOf(List.class);
						assertThat((List<?>) cacheValueCaptor.getValue()).hasSize(2)
										.allSatisfy(item -> assertThat(item).isInstanceOf(WorkingExperienceVo.class));
				}
				
				@Test
				void shouldReturnEmptyList_whenUserHasNoExperience() {
						String cacheKey = CacheKeys.experience(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(null);
						when(workingExperienceBaseService.queryListByUserId(userId)).thenReturn(new ArrayList<>());
						when(keyResponsibilityService.queryListByUserId(userId)).thenReturn(new ArrayList<>());
						
						BaseVo<List<WorkingExperienceVo>> result = workingExpService.getWorkingExperiencesForAdmin(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).isEmpty();
						verify(myRedisTemplate).set(eq(cacheKey), anyList(), anyLong(), any());
				}
		}
		
		@Nested
		class GetWorkingExperiencesForPublic {
				
				@Test
				void shouldReturnFromCache_whenCacheExists() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						WorkingExperienceVo cached = createCachedVo(
										1,
										"Frontend Developer", "前端工程師", "前端工程师",
										"Tech Corp", "科技公司", "科技公司简",
										"Hong Kong", "香港", "香港简",
										List.of(createKeyVo(1, 1, "Core Dev", "核心開發", "核心开发", "React development", "React 開發", "React 开发"))
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(List.of(cached));
						
						BaseVo<List<WorkingExperiencePublicVo>> result = workingExpService.getWorkingExperiencesForPublic(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).hasSize(1);
						assertThat(result.getData().get(0).getJobTitle()).isEqualTo("Frontend Developer");
						assertThat(result.getData().get(0).getKeyResponsibilities().get(0).getTitle()).isEqualTo("Core Dev");
						
						verify(workingExperienceBaseService, never()).queryListByUserId(anyString());
						verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
				}
				
				@Test
				void shouldSelectZhHkFields_whenLocaleIsZhHkAndTranslationsExist() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
						WorkingExperienceVo cached = createCachedVo(
										1,
										"Frontend Developer", "前端工程師", "前端工程师",
										"Tech Corp", "科技公司", "科技公司简",
										"Hong Kong", "香港", "香港简",
										List.of(createKeyVo(1, 1, "Core Dev", "核心開發", "核心开发", "React development", "React 開發", "React 开发"))
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(List.of(cached));
						
						WorkingExperiencePublicVo vo = workingExpService.getWorkingExperiencesForPublic(userId).getData().get(0);
						KeyResponsibilitiesPublicVo keyVo = vo.getKeyResponsibilities().get(0);
						
						assertThat(vo.getJobTitle()).isEqualTo("前端工程師");
						assertThat(vo.getCompany()).isEqualTo("科技公司");
						assertThat(vo.getLocation()).isEqualTo("香港");
						assertThat(keyVo.getTitle()).isEqualTo("核心開發");
						assertThat(keyVo.getResponsibility()).isEqualTo("React 開發");
				}
				
				@Test
				void shouldSelectZhCnFields_whenLocaleIsZhCnAndTranslationsExist() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_CN);
						WorkingExperienceVo cached = createCachedVo(
										1,
										"Frontend Developer", "前端工程師", "前端工程师",
										"Tech Corp", "科技公司", "科技公司简",
										"Hong Kong", "香港", "香港简",
										List.of(createKeyVo(1, 1, "Core Dev", "核心開發", "核心开发", "React development", "React 開發", "React 开发"))
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(List.of(cached));
						
						WorkingExperiencePublicVo vo = workingExpService.getWorkingExperiencesForPublic(userId).getData().get(0);
						KeyResponsibilitiesPublicVo keyVo = vo.getKeyResponsibilities().get(0);
						
						assertThat(vo.getJobTitle()).isEqualTo("前端工程师");
						assertThat(vo.getCompany()).isEqualTo("科技公司简");
						assertThat(vo.getLocation()).isEqualTo("香港简");
						assertThat(keyVo.getTitle()).isEqualTo("核心开发");
						assertThat(keyVo.getResponsibility()).isEqualTo("React 开发");
				}
				
				@Test
				void shouldFallbackPerField_whenSomeTranslationsMissing() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
						WorkingExperienceVo cached = createCachedVo(
										1,
										"Frontend Developer", null, "前端工程师",
										"Tech Corp", "科技公司", "科技公司简",
										"Hong Kong", "  ", "香港简",
										List.of(createKeyVo(1, 1, "Core Dev", null, "核心开发", "React development", "  ", "React 开发"))
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(List.of(cached));
						
						WorkingExperiencePublicVo vo = workingExpService.getWorkingExperiencesForPublic(userId).getData().get(0);
						KeyResponsibilitiesPublicVo keyVo = vo.getKeyResponsibilities().get(0);
						
						assertThat(vo.getJobTitle()).isEqualTo("Frontend Developer");
						assertThat(vo.getCompany()).isEqualTo("科技公司");
						assertThat(vo.getLocation()).isEqualTo("Hong Kong");
						assertThat(keyVo.getTitle()).isEqualTo("Core Dev");
						assertThat(keyVo.getResponsibility()).isEqualTo("React development");
				}
				
				@Test
				void shouldUseDefaultFields_whenLocaleIsEn() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						WorkingExperience entity = createWorkingExperience(
										1, "2023-05", null,
										"Frontend Developer", "前端工程師", "前端工程师",
										"Tech Corp", "科技公司", "科技公司简",
										"Hong Kong", "香港", "香港简"
						);
						KeyResponsibilities kr = createKeyResponsibility(
										1, 1, "Core Dev", "核心開發", "核心开发",
										"React development", "React 開發", "React 开发"
						);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(workingExperienceBaseService.queryListByUserId(userId)).thenReturn(List.of(entity));
						when(keyResponsibilityService.queryListByUserId(userId)).thenReturn(List.of(kr));
						
						WorkingExperiencePublicVo vo = workingExpService.getWorkingExperiencesForPublic(userId).getData().get(0);
						
						assertThat(vo.getId()).isEqualTo(1);
						assertThat(vo.getJobTitle()).isEqualTo("Frontend Developer");
						assertThat(vo.getCompany()).isEqualTo("Tech Corp");
						assertThat(vo.getLocation()).isEqualTo("Hong Kong");
						assertThat(vo.getKeyResponsibilities()).hasSize(1);
						assertThat(vo.getKeyResponsibilities().get(0).getTitle()).isEqualTo("Core Dev");
						assertThat(vo.getKeyResponsibilities().get(0).getResponsibility()).isEqualTo("React development");
						verify(myRedisTemplate).set(eq(CacheKeys.experience(userId)), any(), anyLong(), any());
				}
				
				@Test
				void shouldReturnEmptyList_whenUserHasNoExperience() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(workingExperienceBaseService.queryListByUserId(userId)).thenReturn(List.of());
						when(keyResponsibilityService.queryListByUserId(userId)).thenReturn(List.of());
						
						BaseVo<List<WorkingExperiencePublicVo>> result = workingExpService.getWorkingExperiencesForPublic(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).isEmpty();
				}
		}
		
		@Nested
		class AddWorkingExperiences {
				
				@Test
				void shouldSuccess_whenValidInput() {
						List<KeyRespDto> responsibilities = List.of(
										createKeyRespDto(1, "Core Dev", "React development"),
										createKeyRespDto(1, "UI/UX", "Figma to code")
						);
						WorkingExpDto dto = createWorkingExpDto(
										"2023-05", null, "Frontend Developer",
										"Tech Corp", "Hong Kong", responsibilities
						);
						
						when(workingExperienceBaseService.insert(any(WorkingExperience.class))).thenAnswer(invocation -> {
								WorkingExperience we = invocation.getArgument(0);
								we.setId(1);
								return true;
						});
						when(keyResponsibilityService.insertBatch(anyList())).thenReturn(true);
						
						BaseVo<Void> result = workingExpService.addWorkingExperiences(dto, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						
						ArgumentCaptor<WorkingExperience> weCaptor = ArgumentCaptor.forClass(WorkingExperience.class);
						verify(workingExperienceBaseService).insert(weCaptor.capture());
						assertThat(weCaptor.getValue().getUserId()).isEqualTo(userId);
						assertThat(weCaptor.getValue().getJobTitle()).isEqualTo("Frontend Developer");
						
						@SuppressWarnings("unchecked")
						ArgumentCaptor<List<KeyResponsibilities>> krCaptor = ArgumentCaptor.forClass(List.class);
						verify(keyResponsibilityService).insertBatch(krCaptor.capture());
						assertThat(krCaptor.getValue()).hasSize(2)
										.allSatisfy(kr -> assertThat(kr.getWorkingId()).isEqualTo(1));
						
						verify(myRedisTemplate).delete(CacheKeys.experience(userId));
				}
				
				@Test
				void shouldSuccess_whenNoResponsibilities() {
						WorkingExpDto dto = createWorkingExpDto(
										"2023-05", null, "Frontend Developer",
										"Tech Corp", "Hong Kong", new ArrayList<>()
						);
						
						when(workingExperienceBaseService.insert(any(WorkingExperience.class))).thenReturn(true);
						
						BaseVo<Void> result = workingExpService.addWorkingExperiences(dto, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						verify(workingExperienceBaseService).insert(any(WorkingExperience.class));
						verify(keyResponsibilityService, never()).insertBatch(anyList());
						verify(myRedisTemplate).delete(CacheKeys.experience(userId));
				}
				
				@Test
				void shouldThrowException_whenStartDateIsEmpty() {
						WorkingExpDto dto = createWorkingExpDto(
										"", null, "Frontend Developer",
										"Tech Corp", "Hong Kong", new ArrayList<>()
						);
						
						assertThatThrownBy(() -> workingExpService.addWorkingExperiences(dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(workingExperienceBaseService, never()).insert(any(WorkingExperience.class));
						verify(myRedisTemplate, never()).delete(anyString());
				}
				
				@Test
				void shouldThrowException_whenJobTitleIsEmpty() {
						WorkingExpDto dto = createWorkingExpDto(
										"2023-05", null, "",
										"Tech Corp", "Hong Kong", new ArrayList<>()
						);
						
						assertThatThrownBy(() -> workingExpService.addWorkingExperiences(dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(workingExperienceBaseService, never()).insert(any(WorkingExperience.class));
				}
				
				@Test
				void shouldThrowException_whenCompanyIsEmpty() {
						WorkingExpDto dto = createWorkingExpDto(
										"2023-05", null, "Frontend Developer",
										"", "Hong Kong", new ArrayList<>()
						);
						
						assertThatThrownBy(() -> workingExpService.addWorkingExperiences(dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
				}
				
				@Test
				void shouldThrowException_whenLocationIsEmpty() {
						WorkingExpDto dto = createWorkingExpDto(
										"2023-05", null, "Frontend Developer",
										"Tech Corp", "", new ArrayList<>()
						);
						
						assertThatThrownBy(() -> workingExpService.addWorkingExperiences(dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
				}
				
				@Test
				void shouldThrowException_whenResponsibilityIsEmpty() {
						WorkingExpDto dto = createWorkingExpDto(
										"2023-05", null, "Frontend Developer",
										"Tech Corp", "Hong Kong",
										List.of(createKeyRespDto(1, "Core Dev", ""))
						);
						
						assertThatThrownBy(() -> workingExpService.addWorkingExperiences(dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(workingExperienceBaseService, never()).insert(any(WorkingExperience.class));
				}
				
				@Test
				void shouldThrowException_whenDtoIsNull() {
						assertThatThrownBy(() -> workingExpService.addWorkingExperiences(null, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
				}
				
				@Test
				void shouldThrowException_whenInsertFails() {
						WorkingExpDto dto = createWorkingExpDto(
										"2023-05", null, "Frontend Developer",
										"Tech Corp", "Hong Kong", new ArrayList<>()
						);
						
						when(workingExperienceBaseService.insert(any(WorkingExperience.class))).thenReturn(false);
						
						assertThatThrownBy(() -> workingExpService.addWorkingExperiences(dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.CREATE_FAILED.getCode());
						
						verify(myRedisTemplate, never()).delete(anyString());
				}
		}
		
		@Nested
		class EditWorkingExperiences {
				
				@Test
				void shouldSuccess_whenValidInput() {
						Integer expId = 1;
						List<KeyRespDto> responsibilities = List.of(
										createKeyRespDto(1, "Core Dev", "React development"),
										createKeyRespDto(1, "API", "REST API integration")
						);
						WorkingExpDto dto = createWorkingExpDto(
										"2023-05", "2024-12", "Senior Frontend Developer",
										"Tech Corp", "Hong Kong", responsibilities
						);
						
						when(keyResponsibilityService.deleteByUserIdAndWorkingId(expId, userId)).thenReturn(true);
						when(keyResponsibilityService.insertBatch(anyList())).thenReturn(true);
						when(workingExperienceBaseService.updateByUserIdAndPK(
										expId, userId,
										"2023-05", "2024-12",
										"Senior Frontend Developer", null, null,
										"Tech Corp", null, null,
										"Hong Kong", null, null
						)).thenReturn(true);
						
						BaseVo<Void> result = workingExpService.editWorkingExperiences(expId, dto, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						verify(keyResponsibilityService).deleteByUserIdAndWorkingId(expId, userId);
						verify(keyResponsibilityService).insertBatch(anyList());
						verify(myRedisTemplate).delete(CacheKeys.experience(userId));
				}
				
				@Test
				void shouldSuccess_whenNoResponsibilities() {
						Integer expId = 1;
						WorkingExpDto dto = createWorkingExpDto(
										"2023-05", "2024-12", "Senior Frontend Developer",
										"Tech Corp", "Hong Kong", new ArrayList<>()
						);
						
						when(keyResponsibilityService.deleteByUserIdAndWorkingId(expId, userId)).thenReturn(true);
						when(workingExperienceBaseService.updateByUserIdAndPK(
										anyInt(), anyString(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()
						)).thenReturn(true);
						
						BaseVo<Void> result = workingExpService.editWorkingExperiences(expId, dto, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						verify(keyResponsibilityService).deleteByUserIdAndWorkingId(expId, userId);
						verify(keyResponsibilityService, never()).insertBatch(anyList());
						verify(myRedisTemplate).delete(CacheKeys.experience(userId));
				}
				
				@Test
				void shouldThrowException_whenUpdateFails() {
						Integer expId = 1;
						WorkingExpDto dto = createWorkingExpDto(
										"2023-05", "2024-12", "Senior Frontend Developer",
										"Tech Corp", "Hong Kong", new ArrayList<>()
						);
						
						when(keyResponsibilityService.deleteByUserIdAndWorkingId(expId, userId)).thenReturn(true);
						when(workingExperienceBaseService.updateByUserIdAndPK(
										anyInt(), anyString(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()
						)).thenReturn(false);
						
						assertThatThrownBy(() -> workingExpService.editWorkingExperiences(expId, dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.UPDATE_FAILED.getCode());
						
						verify(myRedisTemplate, never()).delete(anyString());
				}
				
				@Test
				void shouldThrowException_whenDtoInvalid() {
						Integer expId = 1;
						WorkingExpDto dto = createWorkingExpDto(
										"", null, "",
										"Tech Corp", "", new ArrayList<>()
						);
						
						assertThatThrownBy(() -> workingExpService.editWorkingExperiences(expId, dto, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(keyResponsibilityService, never()).deleteByUserIdAndWorkingId(anyInt(), anyString());
						verify(workingExperienceBaseService, never()).updateByUserIdAndPK(
										anyInt(), anyString(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()
						);
				}
		}
		
		@Nested
		class DeleteWorkingExperiences {
				
				@Test
				void shouldSuccess_whenRecordExists() {
						Integer expId = 1;
						
						when(workingExperienceBaseService.deleteByUserIdAndPK(expId, userId)).thenReturn(true);
						when(keyResponsibilityService.deleteByUserIdAndWorkingId(expId, userId)).thenReturn(true);
						
						BaseVo<Void> result = workingExpService.deleteWorkingExperiences(expId, userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						verify(workingExperienceBaseService).deleteByUserIdAndPK(expId, userId);
						verify(keyResponsibilityService).deleteByUserIdAndWorkingId(expId, userId);
						verify(myRedisTemplate).delete(CacheKeys.experience(userId));
				}
				
				@Test
				void shouldThrowException_whenWorkingExperienceNotFound() {
						Integer expId = 999;
						
						when(workingExperienceBaseService.deleteByUserIdAndPK(expId, userId)).thenReturn(false);
						
						assertThatThrownBy(() -> workingExpService.deleteWorkingExperiences(expId, userId))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.RESOURCE_NOT_FOUND.getCode());
						
						verify(keyResponsibilityService, never()).deleteByUserIdAndWorkingId(anyInt(), anyString());
						verify(myRedisTemplate, never()).delete(anyString());
				}
		}
}
