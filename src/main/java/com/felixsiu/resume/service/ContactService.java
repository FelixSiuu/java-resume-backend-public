package com.felixsiu.resume.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.i18n.SupportedLocale;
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
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ContactService {
		
		@Autowired
		ContactMapper contactMapper;
		
		@Autowired
		private MyRedisTemplate myRedisTemplate;
		
		private static final long CACHE_TTL = 10;
		private static final TimeUnit CACHE_TTL_UNIT = TimeUnit.MINUTES;
		
		/**
		 * 載入聯繫方式 entity（單一 cache key）
		 */
		private Contact getContactEntity(String userId) {
				String cacheKey = CacheKeys.contact(userId);
				Contact cached = myRedisTemplate.get(cacheKey, new TypeReference<Contact>() {
				});
				if (cached != null) {
						log.debug("cache contact hit");
						return cached;
				}
				
				log.debug("contact cache miss, querying DB");
				
				LambdaQueryWrapper<Contact> lambdaQueryWrapper = new LambdaQueryWrapper<>();
				lambdaQueryWrapper.eq(Contact::getUserId, userId);
				Contact contact = contactMapper.selectOne(lambdaQueryWrapper);
				
				if (contact == null) {
						contact = new Contact();
				}
				
				myRedisTemplate.set(cacheKey, contact, CACHE_TTL, CACHE_TTL_UNIT);
				
				return contact;
		}
		
		/**
		 * 查詢聯繫方式（admin）
		 */
		public BaseVo<ContactVo> getContact(String userId) {
				return BaseVo.success(convertToVo(getContactEntity(userId)));
		}
		
		/**
		 * 查詢聯繫方式(public)
		 * 依 publicMap 開關回傳欄位。開關為開時回傳實際值，關閉時該欄位回 null
		 *
		 * @param userId user id
		 * @return ContactPublicVo
		 */
		public BaseVo<ContactPublicVo> getContactForPublicApi(String userId) {
				return BaseVo.success(contactVoForPublicApi(getContactEntity(userId)));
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
				
				myRedisTemplate.delete(CacheKeys.contact(userId));
				
				return BaseVo.success(null);
		}
		
		private ContactVo convertToVo(Contact entity) {
				ContactVo vo = new ContactVo();
				vo.setEmail(entity.getEmail());
				vo.setPhone(entity.getPhone());
				vo.setDisplayName(entity.getDisplayName());
				vo.setAddress(entity.getAddress());
				vo.setAddressZhHk(entity.getAddressZhHk());
				vo.setAddressZhCn(entity.getAddressZhCn());
				vo.setTitle(entity.getTitle());
				vo.setTitleZhHk(entity.getTitleZhHk());
				vo.setTitleZhCn(entity.getTitleZhCn());
				vo.setPublicMap(entity.getPublicMap());
				vo.setSocialLinks(entity.getSocialLinks());
				vo.setCreateTime(entity.getCreateTime());
				vo.setUpdateTime(entity.getUpdateTime());
				return vo;
		}
		
		private ContactPublicVo contactVoForPublicApi(Contact e) {
				Locale requestLocale = LocaleContextHolder.getLocale();
				
				String title;
				if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(e.getTitleZhHk())) {
						title = e.getTitleZhHk();
				} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(e.getTitleZhCn())) {
						title = e.getTitleZhCn();
				} else {
						title = e.getTitle();
				}
				
				String address;
				if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(e.getAddressZhHk())) {
						address = e.getAddressZhHk();
				} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(e.getAddressZhCn())) {
						address = e.getAddressZhCn();
				} else {
						address = e.getAddress();
				}
				
				Map<String, Boolean> publicMap = Optional.ofNullable(e.getPublicMap()).orElseGet(HashMap::new);
				Map<String, String> sourceLinks = Optional.ofNullable(e.getSocialLinks()).orElseGet(HashMap::new);
				Map<String, String> socialLinks = new HashMap<>();
				ContactPublicVo vo = new ContactPublicVo();
				vo.setEmail(Boolean.TRUE.equals(publicMap.get("email")) ? e.getEmail() : null);
				vo.setPhone(Boolean.TRUE.equals(publicMap.get("phone")) ? e.getPhone() : null);
				vo.setDisplayName(Boolean.TRUE.equals(publicMap.get("displayName")) ? e.getDisplayName() : null);
				vo.setAddress(Boolean.TRUE.equals(publicMap.get("address")) ? address : null);
				vo.setTitle(Boolean.TRUE.equals(publicMap.get("title")) ? title : null);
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
