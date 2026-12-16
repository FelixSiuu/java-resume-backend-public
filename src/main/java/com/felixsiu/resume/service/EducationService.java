package com.felixsiu.resume.service;

import com.fasterxml.jackson.core.type.TypeReference;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class EducationService {
		@Autowired
		private EducationBaseService educationBaseService;
		@Autowired
		private MyRedisTemplate myRedisTemplate;  // ✅ 使用自定义模板
		
		private static final long CACHE_TTL = 10;
		private static final TimeUnit CACHE_TTL_UNIT = TimeUnit.MINUTES;
		
		/**
		 * 獲取我的教育
		 */
		private List<Education> getEducation(String userId) {
				String cacheKey = CacheKeys.education(userId);
				
				// 先從 Redis 查
				List<Education> cached = myRedisTemplate.get(cacheKey, new TypeReference<List<Education>>() {
				});
				if (cached != null) {
						log.debug("cache hit");
						return cached;
				}
				
				// 2. 缓存未命中，查 MySQL
				log.debug("cache miss, querying DB");
				
				List<Education> educationList = educationBaseService.queryListByUserId(userId);
				
				// 3. 寫入緩存
				myRedisTemplate.set(cacheKey, educationList, CACHE_TTL, CACHE_TTL_UNIT);
				
				return educationList;
		}
		
		/**
		 * 獲取我的教育 (admin)
		 */
		public BaseVo<List<EducationVo>> getEducationForAdmin(String userId) {
				List<Education> educationList = getEducation(userId);
				
				List<EducationVo> voList = educationList.stream().map(e -> {
						EducationVo vo = new EducationVo();
						vo.setId(e.getId());
						vo.setStartDate(e.getStartDate());
						vo.setEndDate(e.getEndDate());
						vo.setDegree(e.getDegree());
						vo.setDegreeZhHk(e.getDegreeZhHk());
						vo.setDegreeZhCn(e.getDegreeZhCn());
						vo.setMajor(e.getMajor());
						vo.setMajorZhHk(e.getMajorZhHk());
						vo.setMajorZhCn(e.getMajorZhCn());
						vo.setInstitution(e.getInstitution());
						vo.setInstitutionZhHk(e.getInstitutionZhHk());
						vo.setInstitutionZhCn(e.getInstitutionZhCn());
						vo.setLocation(e.getLocation());
						vo.setLocationZhHk(e.getLocationZhHk());
						vo.setLocationZhCn(e.getLocationZhCn());
						return vo;
				}).toList();
				
				return BaseVo.success(voList);
		}
		
		/**
		 * 獲取我的教育 (public)
		 */
		public BaseVo<List<EducationPublicVo>> getEducationForPublic(String userId) {
				List<Education> educationList = getEducation(userId);
				Locale requestLocale = LocaleContextHolder.getLocale();
				
				List<EducationPublicVo> voList = educationList.stream().map(e -> {
						String degree;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(e.getDegreeZhHk())) {
								degree = e.getDegreeZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(e.getDegreeZhCn())) {
								degree = e.getDegreeZhCn();
						} else {
								degree = e.getDegree();
						}
						
						String major;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(e.getMajorZhHk())) {
								major = e.getMajorZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(e.getMajorZhCn())) {
								major = e.getMajorZhCn();
						} else {
								major = e.getMajor();
						}
						
						String institution;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(e.getInstitutionZhHk())) {
								institution = e.getInstitutionZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(e.getInstitutionZhCn())) {
								institution = e.getInstitutionZhCn();
						} else {
								institution = e.getInstitution();
						}
						
						String location;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(e.getLocationZhHk())) {
								location = e.getLocationZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(e.getLocationZhCn())) {
								location = e.getLocationZhCn();
						} else {
								location = e.getLocation();
						}
						
						EducationPublicVo vo = new EducationPublicVo();
						vo.setId(e.getId());
						vo.setStartDate(e.getStartDate());
						vo.setEndDate(e.getEndDate());
						vo.setDegree(degree);
						vo.setMajor(major);
						vo.setInstitution(institution);
						vo.setLocation(location);
						return vo;
				}).toList();
				
				return BaseVo.success(voList);
		}
		
		/**
		 * 修改我的教育
		 */
		public BaseVo<Void> editEducation(Integer id, EduDto eduDto, String userId) {
				
				if (isPostBodyNotOk(eduDto)) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				boolean updateSuccess = educationBaseService.updateByUserIdAndPK(
								id,
								userId,
								eduDto.startDate(),
								eduDto.endDate(),
								eduDto.institution(),
								eduDto.institutionZhHk(),
								eduDto.institutionZhCn(),
								eduDto.major(),
								eduDto.majorZhHk(),
								eduDto.majorZhCn(),
								eduDto.location(),
								eduDto.locationZhHk(),
								eduDto.locationZhCn(),
								eduDto.degree(),
								eduDto.degreeZhHk(),
								eduDto.degreeZhCn()
				);
				if (!updateSuccess) {
						throw new BusinessException(ErrorMap.CONTENT_UNCHANGED);
				}
				
				myRedisTemplate.delete(CacheKeys.education(userId));
				
				return BaseVo.success(null);
		}
		
		/**
		 * 添加我的教育
		 */
		public BaseVo<Void> addEducation(EduDto eduDto, String userId) {
				
				if (isPostBodyNotOk(eduDto)) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				Education education = new Education();
				education.setStartDate(eduDto.startDate());
				education.setEndDate(eduDto.endDate());
				education.setInstitution(eduDto.institution());
				education.setInstitutionZhHk(eduDto.institutionZhHk());
				education.setInstitutionZhCn(eduDto.institutionZhCn());
				education.setMajor(eduDto.major());
				education.setMajorZhHk(eduDto.majorZhHk());
				education.setMajorZhCn(eduDto.majorZhCn());
				education.setLocation(eduDto.location());
				education.setLocationZhHk(eduDto.locationZhHk());
				education.setLocationZhCn(eduDto.locationZhCn());
				education.setDegree(eduDto.degree());
				education.setDegreeZhHk(eduDto.degreeZhHk());
				education.setDegreeZhCn(eduDto.degreeZhCn());
				education.setUserId(userId);
				
				boolean insertSuccess = educationBaseService.insert(education);
				if (!insertSuccess) {
						throw new BusinessException(ErrorMap.CREATE_FAILED);
				}
				
				myRedisTemplate.delete(CacheKeys.education(userId));
				
				return BaseVo.success(null);
		}
		
		/**
		 * 刪除我的教育
		 */
		public BaseVo<Void> deleteEducation(Integer id, String userId) {
				
				boolean deleteSuccess = educationBaseService.deleteByUserIdAndPK(id, userId);
				if (!deleteSuccess) {
						throw new BusinessException(ErrorMap.RESOURCE_NOT_FOUND);
				}
				
				myRedisTemplate.delete(CacheKeys.education(userId));
				
				return BaseVo.success(null);
		}
		
		boolean isPostBodyNotOk(EduDto eduDto) {
				return eduDto == null ||
								!StringUtils.hasText(eduDto.startDate()) ||
								!StringUtils.hasText(eduDto.endDate()) ||
								!StringUtils.hasText(eduDto.institution()) ||
								!StringUtils.hasText(eduDto.major()) ||
								!StringUtils.hasText(eduDto.location());
		}
}
