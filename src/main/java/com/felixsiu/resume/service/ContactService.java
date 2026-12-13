package com.felixsiu.resume.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.dto.ContactDto;
import com.felixsiu.resume.model.entity.Contact;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.model.vo.ContactPublicVo;
import com.felixsiu.resume.model.vo.ContactVo;
import com.felixsiu.resume.repository.ContactMapper;
import com.felixsiu.resume.utils.CacheKeys;
import com.felixsiu.resume.utils.MyRedisTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ContactService {
		
		@Autowired
		ContactMapper contactMapper;
		
		@Autowired
		private MyRedisTemplate myRedisTemplate;  // ✅ 使用自定义模板
		
		private static final long CACHE_TTL = 10;
		private static final TimeUnit CACHE_TTL_UNIT = TimeUnit.MINUTES;
		
		/**
		 * 查詢聯繫方式
		 */
		public BaseVo<ContactVo> getContact(String userId) {
				
				// 1. 先從 Redis 查
				String cacheKey = CacheKeys.contact(userId);
				ContactVo cached = myRedisTemplate.get(cacheKey, new TypeReference<ContactVo>() {
				});
				if (cached != null) {
						log.debug("cache contact hit");
						return BaseVo.success(cached);
				}
				
				// 2. 缓存未命中，查 MySQL
				log.debug("contact cache miss, querying DB");
				
				LambdaQueryWrapper<Contact> lambdaQueryWrapper = new LambdaQueryWrapper<>();
				lambdaQueryWrapper.eq(Contact::getUserId, userId);
				Contact contact = contactMapper.selectOne(lambdaQueryWrapper);
				
				if (contact == null) {
						contact = new Contact();
				}
				
				ContactVo contactVo = convertToVo(contact);
				
				// 3. 寫入緩存
				myRedisTemplate.set(cacheKey, contactVo, CACHE_TTL, CACHE_TTL_UNIT);
				
				return BaseVo.success(contactVo);
		}
		
		/**
		 * 查詢聯繫方式(public)
		 * 依 publicMap 開關回傳欄位。開關為開時回傳實際值，關閉時該欄位回 null
		 *
		 * @param userId user id
		 * @return ContactPublicVo
		 */
		public BaseVo<ContactPublicVo> getContactForPublicApi(String userId) {
				String cacheKey = CacheKeys.contactPublic(userId);
				ContactPublicVo cached = myRedisTemplate.get(cacheKey, new TypeReference<ContactPublicVo>() {
				});
				if (cached != null) {
						log.debug("cache contact public hit");
						return BaseVo.success(cached);
				}
				
				log.debug("contact public cache miss, querying DB");
				
				LambdaQueryWrapper<Contact> lambdaQueryWrapper = new LambdaQueryWrapper<>();
				lambdaQueryWrapper.eq(Contact::getUserId, userId);
				Contact contact = contactMapper.selectOne(lambdaQueryWrapper);
				
				if (contact == null) {
						contact = new Contact();
				}
				
				ContactPublicVo contactPublicVo = contactVoForPublicApi(contact);
				
				myRedisTemplate.set(cacheKey, contactPublicVo, CACHE_TTL, CACHE_TTL_UNIT);
				
				return BaseVo.success(contactPublicVo);
		}
		
		/**
		 * 更新聯繫方式
		 */
		public BaseVo<Void> updateContact(String userId, ContactDto contactDto) {
				
				if (contactDto == null) {
						throw new BusinessException(ErrorMap.MISSING_PARAM);
				}
				
				LambdaQueryWrapper<Contact> lambdaQueryWrapper = new LambdaQueryWrapper<>();
				lambdaQueryWrapper.eq(Contact::getUserId, userId);
				Contact existing = contactMapper.selectOne(lambdaQueryWrapper);
				
				Contact contact = convertToEntity(contactDto);
				contact.setUserId(userId);
				
				if (existing == null) {
						int res = contactMapper.insert(contact);
						
						if (res == 0) {
								throw new BusinessException(ErrorMap.CONTENT_UNCHANGED);
						}
				} else {
						contact.setId(existing.getId());
						int res = contactMapper.updateById(contact);
						
						if (res == 0) {
								throw new BusinessException(ErrorMap.CONTENT_UNCHANGED);
						}
				}
				
				// ✅ 清除缓存
				myRedisTemplate.delete(CacheKeys.contact(userId));
				myRedisTemplate.delete(CacheKeys.contactPublic(userId));
				
				return BaseVo.success(null);
		}
		
		private ContactVo convertToVo(Contact entity) {
				ContactVo vo = new ContactVo();
				vo.setEmail(entity.getEmail());
				vo.setPhone(entity.getPhone());
				vo.setDisplayName(entity.getDisplayName());
				vo.setAddress(entity.getAddress());
				vo.setTitle(entity.getTitle());
				vo.setPublicMap(entity.getPublicMap());
				vo.setSocialLinks(entity.getSocialLinks());
				vo.setCreateTime(entity.getCreateTime());
				vo.setUpdateTime(entity.getUpdateTime());
				return vo;
		}
		
		private ContactPublicVo contactVoForPublicApi(Contact e) {
				Map<String, Boolean> publicMap = Optional.ofNullable(e.getPublicMap()).orElseGet(HashMap::new);
				Map<String, String> sourceLinks = Optional.ofNullable(e.getSocialLinks()).orElseGet(HashMap::new);
				Map<String, String> socialLinks = new HashMap<>();
				ContactPublicVo vo = new ContactPublicVo();
				vo.setEmail(Boolean.TRUE.equals(publicMap.get("email")) ? e.getEmail() : null);
				vo.setPhone(Boolean.TRUE.equals(publicMap.get("phone")) ? e.getPhone() : null);
				vo.setDisplayName(Boolean.TRUE.equals(publicMap.get("displayName")) ? e.getDisplayName() : null);
				vo.setAddress(Boolean.TRUE.equals(publicMap.get("address")) ? e.getAddress() : null);
				vo.setTitle(Boolean.TRUE.equals(publicMap.get("title")) ? e.getTitle() : null);
				socialLinks.put("github", Boolean.TRUE.equals(publicMap.get("github")) ? sourceLinks.get("github") : null);
				socialLinks.put("linkedin", Boolean.TRUE.equals(publicMap.get("linkedin")) ? sourceLinks.get("linkedin") : null);
				vo.setSocialLinks(socialLinks);
				return vo;
		}
		
		private Contact convertToEntity(ContactDto dto) {
				Contact contact = new Contact();
				contact.setDisplayName(dto.getDisplayName());
				contact.setTitle(dto.getTitle());
				contact.setTitleZhHk(dto.getTitleZhHk());
				contact.setTitleZhCn(dto.getTitleZhCn());
				contact.setEmail(dto.getEmail());
				contact.setPhone(dto.getPhone());
				contact.setSocialLinks(dto.getSocialLinks());
				contact.setPublicMap(dto.getPublicMap());
				contact.setAddress(dto.getAddress());
				contact.setAddressZhHk(dto.getAddressZhHk());
				contact.setAddressZhCn(dto.getAddressZhCn());
				return contact;
		}
		
}
