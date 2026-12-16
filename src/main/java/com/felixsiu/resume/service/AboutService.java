package com.felixsiu.resume.service;

import com.fasterxml.jackson.core.type.TypeReference;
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
public class AboutService {
		@Autowired
		private AboutBaseService aboutBaseService;
		@Autowired
		private MyRedisTemplate myRedisTemplate;  // ✅ 使用自定义模板
		
		private static final long CACHE_TTL = 10;
		private static final TimeUnit CACHE_TTL_UNIT = TimeUnit.MINUTES;
		
		/**
		 * 獲取關於我
		 */
		private List<About> getAboutMe(String userId) {
				String cacheKey = CacheKeys.about(userId);
				
				// 先從 Redis 查
				List<About> cached = myRedisTemplate.get(cacheKey, new TypeReference<List<About>>() {
				});
				if (cached != null) {
						log.debug("cache hit");
						return cached;
				}
				
				// 2. 缓存未命中，查 MySQL
				log.debug("cache miss, querying DB");
				
				List<About> aboutMeList = aboutBaseService.queryListByUserId(userId);
				
				// 3. 寫入緩存
				myRedisTemplate.set(cacheKey, aboutMeList, CACHE_TTL, CACHE_TTL_UNIT);
				
				return aboutMeList;
		}
		
		/**
		 * 獲取關於我（admin）
		 */
		public BaseVo<List<AboutVo>> getAboutMeForAdmin(String userId) {
				List<About> aboutMeList = getAboutMe(userId);
				
				List<AboutVo> aboutVoList = aboutMeList.stream().map(e -> {
						AboutVo vo = new AboutVo();
						vo.setId(e.getId());
						vo.setParagraph(e.getParagraph());
						vo.setParagraphZhHk(e.getParagraphZhHk());
						vo.setParagraphZhCn(e.getParagraphZhCn());
						vo.setCreateTime(e.getCreateTime());
						vo.setUpdateTime(e.getUpdateTime());
						return vo;
				}).toList();
				
				return BaseVo.success(aboutVoList);
		}
		
		/**
		 * 獲取關於我（public）
		 */
		public BaseVo<List<AboutPublicVo>> getAboutMeForPublic(String userId) {
				List<About> aboutMeList = getAboutMe(userId);
				Locale requestLocale = LocaleContextHolder.getLocale();
				
				List<AboutPublicVo> voList = aboutMeList.stream().map(e -> {
						String paragraph;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(e.getParagraphZhHk())) {
								paragraph = e.getParagraphZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(e.getParagraphZhCn())) {
								paragraph = e.getParagraphZhCn();
						} else {
								paragraph = e.getParagraph();
						}
						
						AboutPublicVo vo = new AboutPublicVo();
						vo.setId(e.getId());
						vo.setParagraph(paragraph);
						vo.setCreateTime(e.getCreateTime());
						vo.setUpdateTime(e.getUpdateTime());
						return vo;
				}).toList();
				
				return BaseVo.success(voList);
		}
		
		/**
		 * 編輯某一段落的關於我
		 */
		public BaseVo<Void> editAbout(Integer id, AboutDto aboutDto, String userId) {
				if (aboutDto == null || !StringUtils.hasText(aboutDto.paragraph())) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				boolean updateSuccess = aboutBaseService.updateByUserIdAndPK(id, userId, aboutDto.paragraph(), aboutDto.paragraphZhHk(), aboutDto.paragraphZhCn());
				
				if (!updateSuccess) {
						throw new BusinessException(ErrorMap.CONTENT_UNCHANGED);
				}
				
				// ✅ 清除缓存
				myRedisTemplate.delete(CacheKeys.about(userId));
				
				return BaseVo.success(null);
		}
		
		/**
		 * 刪除關於我
		 */
		public BaseVo<Void> deleteAbout(Integer id, String userId) {
				
				boolean deleteSuccess = aboutBaseService.deleteByUserIdAndPK(id, userId);
				
				if (!deleteSuccess) {
						throw new BusinessException(ErrorMap.RESOURCE_NOT_FOUND);
				}
				
				// ✅ 清除缓存
				myRedisTemplate.delete(CacheKeys.about(userId));
				
				return BaseVo.success(null);
		}
		
		/**
		 * 添加關於我
		 */
		public BaseVo<Void> addAbout(AboutDto aboutDto, String userId) {
				
				if (aboutDto == null || !StringUtils.hasText(aboutDto.paragraph())) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				About about = new About();
				about.setParagraph(aboutDto.paragraph());
				about.setParagraphZhHk(aboutDto.paragraphZhHk());
				about.setParagraphZhCn(aboutDto.paragraphZhCn());
				about.setUserId(userId);
				
				boolean insertSuccess = aboutBaseService.insert(about);
				
				if (!insertSuccess) {
						throw new BusinessException(ErrorMap.CREATE_FAILED);
				}
				
				// ✅ 清除缓存
				myRedisTemplate.delete(CacheKeys.about(userId));
				
				return BaseVo.success(null);
		}
}
