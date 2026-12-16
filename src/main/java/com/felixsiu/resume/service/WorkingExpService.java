package com.felixsiu.resume.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.i18n.SupportedLocale;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.dto.KeyRespDto;
import com.felixsiu.resume.model.dto.WorkingExpDto;
import com.felixsiu.resume.model.entity.KeyResponsibilities;
import com.felixsiu.resume.model.entity.WorkingExperience;
import com.felixsiu.resume.model.vo.*;
import com.felixsiu.resume.service.workingexperience.KeyResponsibilityService;
import com.felixsiu.resume.service.workingexperience.WorkingExperienceBaseService;
import com.felixsiu.resume.utils.CacheKeys;
import com.felixsiu.resume.utils.MyRedisTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class WorkingExpService {
		@Autowired
		private WorkingExperienceBaseService workingExperienceBaseService;
		@Autowired
		private KeyResponsibilityService keyResponsibilityService;
		
		@Autowired
		private MyRedisTemplate myRedisTemplate;  // ✅ 使用自定义模板
		
		private static final long CACHE_TTL = 10;
		private static final TimeUnit CACHE_TTL_UNIT = TimeUnit.MINUTES;
		
		/**
		 * 獲取工作經歷
		 * 主表：WorkingExperience
		 * 副表：KeyResponsibilities
		 */
		private List<WorkingExperienceVo> getWorkingExperiences(String userId) {
				String cacheKey = CacheKeys.experience(userId);
				
				// 先從 Redis 查
				List<WorkingExperienceVo> cached = myRedisTemplate.get(cacheKey, new TypeReference<List<WorkingExperienceVo>>() {
				});
				if (cached != null) {
						log.debug("cache hit");
						return cached;
				}
				
				// 2. 缓存未命中，查 MySQL
				log.debug("cache miss, querying DB");
				
				List<WorkingExperience> workingExperienceList = workingExperienceBaseService.queryListByUserId(userId);
				List<KeyResponsibilities> keyResponsibilitiesList = keyResponsibilityService.queryListByUserId(userId);
				
				/*
				 * 根據working_id進行分類，返回
				 * {working_id: List<KeyResponsibilities>}
				 * 類型的數據
				 */
				Map<Integer, List<KeyResponsibilities>> krMap = keyResponsibilitiesList.stream().collect(Collectors.groupingBy(KeyResponsibilities::getWorkingId));
				
				List<WorkingExperienceVo> workingExperienceVoList = workingExperienceList.stream().map(e -> {
						WorkingExperienceVo vo = new WorkingExperienceVo();
						vo.setId(e.getId());
						vo.setStartDate(e.getStartDate());
						vo.setEndDate(e.getEndDate());
						vo.setJobTitle(e.getJobTitle());
						vo.setJobTitleZhHk(e.getJobTitleZhHk());
						vo.setJobTitleZhCn(e.getJobTitleZhCn());
						vo.setCompany(e.getCompany());
						vo.setCompanyZhHk(e.getCompanyZhHk());
						vo.setCompanyZhCn(e.getCompanyZhCn());
						vo.setLocation(e.getLocation());
						vo.setLocationZhHk(e.getLocationZhHk());
						vo.setLocationZhCn(e.getLocationZhCn());
						vo.setCreateTime(e.getCreateTime());
						vo.setUpdateTime(e.getUpdateTime());
						
						// map.getOrDefault()，類似js的 || 賦予默認值，避免null
						List<KeyResponsibilities> keyResponsibilities = krMap.getOrDefault(e.getId(), new ArrayList<>());
						
						vo.setKeyResponsibilities(keyResponsibilities.stream().map(k -> {
								KeyResponsibilitiesVo keyVo = new KeyResponsibilitiesVo();
								keyVo.setId(k.getId());
								keyVo.setWorkingId(k.getWorkingId());
								keyVo.setTitle(k.getTitle());
								keyVo.setTitleZhHk(k.getTitleZhHk());
								keyVo.setTitleZhCn(k.getTitleZhCn());
								keyVo.setResponsibility(k.getResponsibility());
								keyVo.setResponsibilityZhHk(k.getResponsibilityZhHk());
								keyVo.setResponsibilityZhCn(k.getResponsibilityZhCn());
								return keyVo;
						}).toList());
						
						return vo;
						
				}).toList();
				
				// 3. 寫入緩存
				myRedisTemplate.set(cacheKey, workingExperienceVoList, CACHE_TTL, CACHE_TTL_UNIT);
				
				return workingExperienceVoList;
		}
		
		/**
		 * 獲取工作經歷 (admin)
		 */
		public BaseVo<List<WorkingExperienceVo>> getWorkingExperiencesForAdmin(String userId) {
				return BaseVo.success(getWorkingExperiences(userId));
		}
		
		/**
		 * 獲取工作經歷 (public)
		 */
		public BaseVo<List<WorkingExperiencePublicVo>> getWorkingExperiencesForPublic(String userId) {
				List<WorkingExperienceVo> voList = getWorkingExperiences(userId);
				Locale requestLocale = LocaleContextHolder.getLocale();
				
				List<WorkingExperiencePublicVo> publicVoList = voList.stream().map(vo -> {
						
						String jobTitle;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getJobTitleZhHk())) {
								jobTitle = vo.getJobTitleZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getJobTitleZhCn())) {
								jobTitle = vo.getJobTitleZhCn();
						} else {
								jobTitle = vo.getJobTitle();
						}
						
						String company;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getCompanyZhHk())) {
								company = vo.getCompanyZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getCompanyZhCn())) {
								company = vo.getCompanyZhCn();
						} else {
								company = vo.getCompany();
						}
						
						String location;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getLocationZhHk())) {
								location = vo.getLocationZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getLocationZhCn())) {
								location = vo.getLocationZhCn();
						} else {
								location = vo.getLocation();
						}
						
						List<KeyResponsibilitiesPublicVo> keyPublicVoList = vo.getKeyResponsibilities().stream().map(keyVo -> {
								String title;
								if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(keyVo.getTitleZhHk())) {
										title = keyVo.getTitleZhHk();
								} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(keyVo.getTitleZhCn())) {
										title = keyVo.getTitleZhCn();
								} else {
										title = keyVo.getTitle();
								}
								
								String responsibility;
								if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(keyVo.getResponsibilityZhHk())) {
										responsibility = keyVo.getResponsibilityZhHk();
								} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(keyVo.getResponsibilityZhCn())) {
										responsibility = keyVo.getResponsibilityZhCn();
								} else {
										responsibility = keyVo.getResponsibility();
								}
								
								KeyResponsibilitiesPublicVo keyPublicVo = new KeyResponsibilitiesPublicVo();
								keyPublicVo.setId(keyVo.getId());
								keyPublicVo.setWorkingId(keyVo.getWorkingId());
								keyPublicVo.setTitle(title);
								keyPublicVo.setResponsibility(responsibility);
								
								return keyPublicVo;
						}).toList();
						
						
						WorkingExperiencePublicVo publicVo = new WorkingExperiencePublicVo();
						publicVo.setId(vo.getId());
						publicVo.setStartDate(vo.getStartDate());
						publicVo.setEndDate(vo.getEndDate());
						publicVo.setCreateTime(vo.getCreateTime());
						publicVo.setUpdateTime(vo.getUpdateTime());
						publicVo.setJobTitle(jobTitle);
						publicVo.setCompany(company);
						publicVo.setLocation(location);
						publicVo.setKeyResponsibilities(keyPublicVoList);
						
						return publicVo;
				}).toList();
				
				return BaseVo.success(publicVoList);
		}
		
		
		/**
		 * 刪除工作經歷
		 */
		@Transactional(rollbackFor = Exception.class)
		public BaseVo<Void> deleteWorkingExperiences(Integer id, String userId) {
				
				boolean deleteWorkingSuccess = workingExperienceBaseService.deleteByUserIdAndPK(id, userId);
				if (!deleteWorkingSuccess) {
						throw new BusinessException(ErrorMap.RESOURCE_NOT_FOUND);
				}
				
				keyResponsibilityService.deleteByUserIdAndWorkingId(id, userId);
				
				myRedisTemplate.delete(CacheKeys.experience(userId));
				
				return BaseVo.success(null);
		}
		
		/**
		 * 編輯工作經歷
		 */
		@Transactional(rollbackFor = Exception.class)
		public BaseVo<Void> editWorkingExperiences(Integer id, WorkingExpDto dto, String userId) {
				
				if (isPostBodyNotOk(dto)) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				List<KeyRespDto> kRListDto = dto.keyResponsibilities();
				
				// 先刪除副表的數據
				keyResponsibilityService.deleteByUserIdAndWorkingId(id, userId);
				
				/*
				 * 再根據新的副表數據完整插入
				 * 如果副表有數據，再插入到副表
				 */
				if (kRListDto != null && !kRListDto.isEmpty()) {
						List<KeyResponsibilities> kRList = kRListDto.stream().map(kRDto -> {
								KeyResponsibilities kR = new KeyResponsibilities();
								kR.setWorkingId(id);
								kR.setTitle(kRDto.title());
								kR.setTitleZhHk(kRDto.titleZhHk());
								kR.setTitleZhCn(kRDto.titleZhCn());
								kR.setResponsibility(kRDto.responsibility());
								kR.setResponsibilityZhHk(kRDto.responsibilityZhHk());
								kR.setResponsibilityZhCn(kRDto.responsibilityZhCn());
								kR.setUserId(userId);
								return kR;
						}).toList();
						
						keyResponsibilityService.insertBatch(kRList);
				}
				
				// 修改主表的數據
				boolean updateWorkingSuccess = workingExperienceBaseService.updateByUserIdAndPK(
								id,
								userId,
								dto.startDate(),
								dto.endDate(),
								dto.jobTitle(),
								dto.jobTitleZhHk(),
								dto.jobTitleZhCn(),
								dto.company(),
								dto.companyZhHk(),
								dto.companyZhCn(),
								dto.location(),
								dto.locationZhHk(),
								dto.locationZhCn()
				);
				if (!updateWorkingSuccess) {
						throw new BusinessException(ErrorMap.UPDATE_FAILED);
				}
				
				myRedisTemplate.delete(CacheKeys.experience(userId));
				
				return BaseVo.success(null);
		}
		
		/**
		 * 添加工作經歷
		 */
		@Transactional(rollbackFor = Exception.class)
		public BaseVo<Void> addWorkingExperiences(WorkingExpDto dto, String userId) {
				
				if (isPostBodyNotOk(dto)) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				// 添加主表的數據
				WorkingExperience workingExperience = new WorkingExperience();
				workingExperience.setStartDate(dto.startDate());
				workingExperience.setEndDate(dto.endDate());
				workingExperience.setJobTitle(dto.jobTitle());
				workingExperience.setJobTitleZhHk(dto.jobTitleZhHk());
				workingExperience.setJobTitleZhCn(dto.jobTitleZhCn());
				workingExperience.setCompany(dto.company());
				workingExperience.setCompanyZhHk(dto.companyZhHk());
				workingExperience.setCompanyZhCn(dto.companyZhCn());
				workingExperience.setLocation(dto.location());
				workingExperience.setLocationZhHk(dto.locationZhHk());
				workingExperience.setLocationZhCn(dto.locationZhCn());
				workingExperience.setUserId(userId);
				boolean insertSuccess = workingExperienceBaseService.insert(workingExperience);
				if (!insertSuccess) {
						throw new BusinessException(ErrorMap.CREATE_FAILED);
				}
				
				List<KeyRespDto> kRListDto = dto.keyResponsibilities();
				if (kRListDto != null && !kRListDto.isEmpty()) {
						Integer newWorkingId = workingExperience.getId();
						List<KeyResponsibilities> kRList = kRListDto.stream().map(kRDto -> {
								KeyResponsibilities kR = new KeyResponsibilities();
								kR.setWorkingId(newWorkingId);
								kR.setTitle(kRDto.title());
								kR.setTitleZhHk(kRDto.titleZhHk());
								kR.setTitleZhCn(kRDto.titleZhCn());
								kR.setResponsibility(kRDto.responsibility());
								kR.setResponsibilityZhHk(kRDto.responsibilityZhHk());
								kR.setResponsibilityZhCn(kRDto.responsibilityZhCn());
								kR.setUserId(userId);
								return kR;
						}).toList();
						
						keyResponsibilityService.insertBatch(kRList);
				}
				
				myRedisTemplate.delete(CacheKeys.experience(userId));
				
				return BaseVo.success(null);
		}
		
		boolean isPostBodyNotOk(WorkingExpDto dto) {
				if (dto == null ||
								!StringUtils.hasText(dto.startDate()) ||
								!StringUtils.hasText(dto.jobTitle()) ||
								!StringUtils.hasText(dto.company()) ||
								!StringUtils.hasText(dto.location())) {
						return true;
				}
				
				List<KeyRespDto> respDtos = dto.keyResponsibilities();
				if (respDtos != null) {
						for (KeyRespDto keyRespDto : respDtos) {
								if (!StringUtils.hasText(keyRespDto.responsibility())) {
										return true;
								}
								
						}
				}
				
				return false;
		}
		
}
