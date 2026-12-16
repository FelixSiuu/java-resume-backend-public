package com.felixsiu.resume.service;

import com.fasterxml.jackson.core.type.TypeReference;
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
public class CoreSkillsService {
		@Autowired
		private CoreSkillsBaseService coreSkillsBaseService;
		@Autowired
		private MyRedisTemplate myRedisTemplate;  // ✅ 使用自定义模板
		
		private static final long CACHE_TTL = 10;
		private static final TimeUnit CACHE_TTL_UNIT = TimeUnit.MINUTES;
		
		/**
		 * 獲取技能
		 */
		private List<CoreSkills> getCoreSkills(String userId) {
				String cacheKey = CacheKeys.skills(userId);
				
				// 先從 Redis 查
				List<CoreSkills> cached = myRedisTemplate.get(cacheKey, new TypeReference<List<CoreSkills>>() {
				});
				if (cached != null) {
						log.debug("cache hit");
						return cached;
				}
				
				// 2. 缓存未命中，查 MySQL
				log.debug("cache miss, querying DB");
				
				List<CoreSkills> coreSkillsList = coreSkillsBaseService.queryListByUserId(userId);
				
				// 3. 寫入緩存
				myRedisTemplate.set(cacheKey, coreSkillsList, CACHE_TTL, CACHE_TTL_UNIT);
				
				return coreSkillsList;
		}
		
		/**
		 * 獲取技能 (admin)
		 */
		public BaseVo<List<CoreSkillVo>> getCoreSkillsForAdmin(String userId) {
				List<CoreSkills> coreSkillsList = getCoreSkills(userId);
				
				List<CoreSkillVo> coreSkillVoList = coreSkillsList.stream().map(e -> {
						CoreSkillVo vo = new CoreSkillVo();
						vo.setId(e.getId());
						vo.setSummary(e.getSummary());
						vo.setSummaryZhHk(e.getSummaryZhHk());
						vo.setSummaryZhCn(e.getSummaryZhCn());
						vo.setDetails(e.getDetails());
						vo.setDetailsZhHk(e.getDetailsZhHk());
						vo.setDetailsZhCn(e.getDetailsZhCn());
						vo.setCreateTime(e.getCreateTime());
						vo.setUpdateTime(e.getUpdateTime());
						return vo;
				}).toList();
				
				return BaseVo.success(coreSkillVoList);
		}
		
		/**
		 * 獲取技能 (public)
		 */
		public BaseVo<List<CoreSkillPublicVo>> getCoreSkillsForPublic(String userId) {
				List<CoreSkills> coreSkillsList = getCoreSkills(userId);
				Locale requestLocale = LocaleContextHolder.getLocale();
				
				List<CoreSkillPublicVo> voList = coreSkillsList.stream().map(e -> {
						String summary;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(e.getSummaryZhHk())) {
								summary = e.getSummaryZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(e.getSummaryZhCn())) {
								summary = e.getSummaryZhCn();
						} else {
								summary = e.getSummary();
						}
						
						String details;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(e.getDetailsZhHk())) {
								details = e.getDetailsZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(e.getDetailsZhCn())) {
								details = e.getDetailsZhCn();
						} else {
								details = e.getDetails();
						}
						
						CoreSkillPublicVo vo = new CoreSkillPublicVo();
						vo.setId(e.getId());
						vo.setSummary(summary);
						vo.setDetails(details);
						vo.setCreateTime(e.getCreateTime());
						vo.setUpdateTime(e.getUpdateTime());
						return vo;
				}).toList();
				
				return BaseVo.success(voList);
		}
		
		/**
		 * 編輯某個技能
		 */
		public BaseVo<Void> editSkill(Integer id, SkillDto skillDto, String userId) {
				
				if (skillDto == null || !StringUtils.hasText(skillDto.summary()) || !StringUtils.hasText(skillDto.details())) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				boolean updateSuccess = coreSkillsBaseService.updateByUserIdAndPK(
								id,
								userId,
								skillDto.summary(),
								skillDto.summaryZhHk(),
								skillDto.summaryZhCn(),
								skillDto.details(),
								skillDto.detailsZhHk(),
								skillDto.detailsZhCn()
				);
				if (!updateSuccess) {
						throw new BusinessException(ErrorMap.CONTENT_UNCHANGED);
				}
				
				myRedisTemplate.delete(CacheKeys.skills(userId));
				
				return BaseVo.success(null);
		}
		
		/**
		 * 刪除某個技能
		 */
		public BaseVo<Void> deleteSkill(Integer id, String userId) {
				
				boolean deleteSuccess = coreSkillsBaseService.deleteByUserIdAndPK(id, userId);
				if (!deleteSuccess) {
						throw new BusinessException(ErrorMap.RESOURCE_NOT_FOUND);
				}
				
				myRedisTemplate.delete(CacheKeys.skills(userId));
				
				return BaseVo.success(null);
		}
		
		/**
		 * 添加技能
		 */
		public BaseVo<Void> addSkill(SkillDto skillDto, String userId) {
				
				if (skillDto == null || !StringUtils.hasText(skillDto.summary()) || !StringUtils.hasText(skillDto.details())) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				CoreSkills coreSkills = new CoreSkills();
				coreSkills.setUserId(userId);
				coreSkills.setSummary(skillDto.summary());
				coreSkills.setSummaryZhHk(skillDto.summaryZhHk());
				coreSkills.setSummaryZhCn(skillDto.summaryZhCn());
				coreSkills.setDetails(skillDto.details());
				coreSkills.setDetailsZhHk(skillDto.detailsZhHk());
				coreSkills.setDetailsZhCn(skillDto.detailsZhCn());
				
				boolean insertSuccess = coreSkillsBaseService.insert(coreSkills);
				if (!insertSuccess) {
						throw new BusinessException(ErrorMap.CREATE_FAILED);
				}
				
				myRedisTemplate.delete(CacheKeys.skills(userId));
				
				return BaseVo.success(null);
		}
}
