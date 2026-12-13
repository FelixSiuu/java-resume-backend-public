package com.felixsiu.resume.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.dto.AboutDto;
import com.felixsiu.resume.model.entity.About;
import com.felixsiu.resume.model.vo.AboutVo;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.repository.AboutMapper;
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
public class AboutService {
		@Autowired
		AboutMapper aboutMapper;
		
		@Autowired
		private MyRedisTemplate myRedisTemplate;  // ✅ 使用自定义模板
		
		private static final long CACHE_TTL = 10;
		private static final TimeUnit CACHE_TTL_UNIT = TimeUnit.MINUTES;
		
		/**
		 * 獲取關於我
		 */
		public BaseVo<List<AboutVo>> getAboutMe(String userId) {
				String cacheKey = CacheKeys.about(userId);
				
				// 先從 Redis 查
				List<AboutVo> cached = myRedisTemplate.get(cacheKey, new TypeReference<List<AboutVo>>() {
				});
				if (cached != null) {
						log.debug("cache hit");
						return BaseVo.success(cached);
				}
				
				// 2. 缓存未命中，查 MySQL
				log.debug("cache miss, querying DB");
				
				LambdaQueryWrapper<About> lambdaQueryWrapper = new LambdaQueryWrapper<>();
				lambdaQueryWrapper.eq(About::getUserId, userId);
				List<About> aboutMeList = aboutMapper.selectList(lambdaQueryWrapper);
				
				List<AboutVo> aboutVoList = aboutMeList.stream().map(e -> {
						AboutVo vo = new AboutVo();
						vo.setId(e.getId());
						vo.setParagraph(e.getParagraph());
						vo.setCreateTime(e.getCreateTime());
						vo.setUpdateTime(e.getUpdateTime());
						return vo;
				}).toList();
				
				// 3. 寫入緩存
				myRedisTemplate.set(cacheKey, aboutVoList, CACHE_TTL, CACHE_TTL_UNIT);
				
				return BaseVo.success(aboutVoList);
		}
		
		/**
		 * 編輯某一段落的關於我
		 */
		public BaseVo<Void> editAbout(Integer id, AboutDto aboutDto, String userId) throws RuntimeException {
				
				if (aboutDto == null || !StringUtils.hasText(aboutDto.paragraph())) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				String paragraph = aboutDto.paragraph();
				
				About about = new About();
				about.setId(id);
				about.setUserId(userId);
				about.setParagraph(paragraph);
				about.setParagraphZhHk(aboutDto.paragraphZhHk());
				about.setParagraphZhCn(aboutDto.paragraphZhCn());
				
				int res = aboutMapper.updateById(about);
				
				if (res == 0) {
						throw new BusinessException(ErrorMap.CONTENT_UNCHANGED);
				}
				
				// ✅ 清除缓存
				myRedisTemplate.delete(CacheKeys.about(userId));
				
				return BaseVo.success(null);
		}
		
		/**
		 * 刪除關於我
		 */
		public BaseVo<Void> deleteAbout(Integer id, String userId) throws RuntimeException {
				
				LambdaQueryWrapper<About> lambdaQueryWrapper = new LambdaQueryWrapper<>();
				lambdaQueryWrapper.eq(About::getUserId, userId).eq(About::getId, id);
				
				int res = aboutMapper.delete(lambdaQueryWrapper);
				
				if (res == 0) {
						throw new BusinessException(ErrorMap.RESOURCE_NOT_FOUND);
				}
				
				// ✅ 清除缓存
				myRedisTemplate.delete(CacheKeys.about(userId));
				
				return BaseVo.success(null);
		}
		
		/**
		 * 添加關於我
		 */
		public BaseVo<Void> addAbout(AboutDto aboutDto, String userId) throws RuntimeException {
				
				if (aboutDto == null || !StringUtils.hasText(aboutDto.paragraph())) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				About about = new About();
				about.setParagraph(aboutDto.paragraph());
				about.setParagraphZhHk(aboutDto.paragraphZhHk());
				about.setParagraphZhCn(aboutDto.paragraphZhCn());
				about.setUserId(userId);
				
				int res = aboutMapper.insert(about);
				
				if (res == 0) {
						throw new BusinessException(ErrorMap.CREATE_FAILED);
				}
				
				// ✅ 清除缓存
				myRedisTemplate.delete(CacheKeys.about(userId));
				
				return BaseVo.success(null);
		}
}
