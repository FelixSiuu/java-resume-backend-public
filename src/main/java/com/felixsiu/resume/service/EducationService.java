package com.felixsiu.resume.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.dto.EduDto;
import com.felixsiu.resume.model.entity.Education;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.model.vo.EducationVo;
import com.felixsiu.resume.repository.EducationMapper;
import com.felixsiu.resume.utils.CacheKeys;
import com.felixsiu.resume.utils.MyRedisTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class EducationService {
		@Autowired
		EducationMapper educationMapper;
		
		@Autowired
		private MyRedisTemplate myRedisTemplate;  // ✅ 使用自定义模板
		
		private static final long CACHE_TTL = 10;
		private static final TimeUnit CACHE_TTL_UNIT = TimeUnit.MINUTES;
		
		/**
		 * 獲取我的教育
		 */
		public BaseVo<List<EducationVo>> getEducation(String userId) {
				String cacheKey = CacheKeys.education(userId);
				
				// 先從 Redis 查
				List<EducationVo> cached = myRedisTemplate.get(cacheKey, new TypeReference<List<EducationVo>>() {
				});
				if (cached != null) {
						log.debug("cache hit");
						return BaseVo.success(cached);
				}
				
				// 2. 缓存未命中，查 MySQL
				log.debug("cache miss, querying DB");
				
				LambdaQueryWrapper<Education> eLambdaQueryWrapper = new LambdaQueryWrapper<>();
				eLambdaQueryWrapper.eq(Education::getUserId, userId).orderByDesc(Education::getId);
				
				List<Education> educationList = educationMapper.selectList(eLambdaQueryWrapper);
				
				List<EducationVo> educationVoList = educationList.stream().map(e -> {
						EducationVo vo = new EducationVo();
						vo.setId(e.getId());
						vo.setStartDate(e.getStartDate());
						vo.setEndDate(e.getEndDate());
						vo.setDegree(e.getDegree());
						vo.setMajor(e.getMajor());
						vo.setInstitution(e.getInstitution());
						vo.setLocation(e.getLocation());
						return vo;
				}).toList();
				
				// 3. 寫入緩存
				myRedisTemplate.set(cacheKey, educationVoList, CACHE_TTL, CACHE_TTL_UNIT);
				
				return BaseVo.success(educationVoList);
		}
		
		/**
		 * 修改我的教育
		 */
		public BaseVo<Void> editEducation(Integer id, EduDto eduDto, String userId) throws RuntimeException {
				
				if (isPostBodyNotOk(eduDto)) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				Education education = new Education();
				education.setId(id);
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
				
				int res = educationMapper.updateById(education);
				
				if (res == 0) {
						throw new BusinessException(ErrorMap.CONTENT_UNCHANGED);
				}
				
				myRedisTemplate.delete(CacheKeys.education(userId));
				
				return BaseVo.success(null);
		}
		
		/**
		 * 添加我的教育
		 */
		public BaseVo<Void> addEducation(EduDto eduDto, String userId) throws RuntimeException {
				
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
				
				int res = educationMapper.insert(education);
				
				if (res == 0) {
						throw new BusinessException(ErrorMap.CREATE_FAILED);
				}
				
				myRedisTemplate.delete(CacheKeys.education(userId));
				
				return BaseVo.success(null);
		}
		
		/**
		 * 刪除我的教育
		 */
		public BaseVo<Void> deleteEducation(Integer id, String userId) throws RuntimeException {
				LambdaQueryWrapper<Education> lambdaQueryWrapper = new LambdaQueryWrapper<>();
				lambdaQueryWrapper.eq(Education::getId, id).eq(Education::getUserId, userId);
				
				int res = educationMapper.delete(lambdaQueryWrapper);
				
				if (res == 0) {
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
