package com.felixsiu.resume.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContactServiceTest {
		
		@Mock
		private ContactMapper contactMapper;
		
		@Mock
		private MyRedisTemplate myRedisTemplate;
		
		@InjectMocks
		private ContactService contactService;
		
		private final String userId = "test-user-123";
		
		@AfterEach
		void clearLocale() {
				LocaleContextHolder.resetLocaleContext();
		}
		
		private Contact createContact(String userId) {
				Contact contact = new Contact();
				contact.setId(1);
				contact.setUserId(userId);
				contact.setDisplayName("Felix Siu");
				contact.setTitle("Full-Stack Developer");
				contact.setTitleZhHk("全端工程師");
				contact.setTitleZhCn("全栈工程师");
				contact.setEmail("felix@example.com");
				contact.setPhone("+852 6845 5092");
				contact.setAddress("Hong Kong, China");
				contact.setAddressZhHk("中國香港");
				contact.setAddressZhCn("中国香港");
				
				Map<String, String> socialLinks = new HashMap<>();
				socialLinks.put("github", "https://github.com/felixsiu");
				socialLinks.put("linkedin", "https://linkedin.com/in/felixsiu");
				contact.setSocialLinks(socialLinks);
				
				Map<String, Boolean> publicMap = new HashMap<>();
				publicMap.put("email", true);
				publicMap.put("phone", false);
				publicMap.put("displayName", false);
				publicMap.put("title", false);
				publicMap.put("address", false);
				publicMap.put("github", true);
				publicMap.put("linkedin", true);
				contact.setPublicMap(publicMap);
				
				contact.setCreateTime(LocalDateTime.of(2024, 1, 1, 10, 0));
				contact.setUpdateTime(LocalDateTime.of(2024, 1, 2, 10, 0));
				return contact;
		}
		
		private ContactDto createContactDto() {
				ContactDto dto = new ContactDto();
				dto.setDisplayName("Felix Siu");
				dto.setTitle("Full-Stack Developer");
				dto.setTitleZhHk("全端工程師");
				dto.setTitleZhCn("全栈工程师");
				dto.setEmail("felix@example.com");
				dto.setPhone("+852 6845 5092");
				dto.setAddress("Hong Kong, China");
				dto.setAddressZhHk("中國香港");
				dto.setAddressZhCn("中国香港");
				
				Map<String, String> socialLinks = new HashMap<>();
				socialLinks.put("github", "https://github.com/felixsiu");
				socialLinks.put("linkedin", "https://linkedin.com/in/felixsiu");
				dto.setSocialLinks(socialLinks);
				
				Map<String, Boolean> publicMap = new HashMap<>();
				publicMap.put("email", true);
				publicMap.put("phone", false);
				dto.setPublicMap(publicMap);
				
				return dto;
		}
		
		@Nested
		class GetContact {
				
				@Test
				void shouldReturnFromCache_whenCacheExists() {
						Contact mockCached = createContact(userId);
						String cacheKey = CacheKeys.contact(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(mockCached);
						
						BaseVo<ContactVo> result = contactService.getContact(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData().getDisplayName()).isEqualTo("Felix Siu");
						assertThat(result.getData().getEmail()).isEqualTo("felix@example.com");
						assertThat(result.getData().getTitleZhHk()).isEqualTo("全端工程師");
						
						verify(myRedisTemplate).get(eq(cacheKey), any());
						verify(contactMapper, never()).selectOne(any(LambdaQueryWrapper.class));
						verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
				}
				
				@Test
				void shouldQueryDatabaseAndCache_whenCacheMissAndContactExists() {
						Contact mockContact = createContact(userId);
						String cacheKey = CacheKeys.contact(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mockContact);
						
						BaseVo<ContactVo> result = contactService.getContact(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData().getDisplayName()).isEqualTo("Felix Siu");
						assertThat(result.getData().getEmail()).isEqualTo("felix@example.com");
						assertThat(result.getData().getTitleZhHk()).isEqualTo("全端工程師");
						assertThat(result.getData().getTitleZhCn()).isEqualTo("全栈工程师");
						assertThat(result.getData().getAddressZhHk()).isEqualTo("中國香港");
						assertThat(result.getData().getAddressZhCn()).isEqualTo("中国香港");
						
						verify(contactMapper).selectOne(any(LambdaQueryWrapper.class));
						verify(myRedisTemplate).set(eq(cacheKey), any(Contact.class), anyLong(), any());
				}
				
				@Test
				void shouldReturnEmptyContact_whenContactNotFound() {
						String cacheKey = CacheKeys.contact(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
						
						BaseVo<ContactVo> result = contactService.getContact(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData()).isNotNull();
						assertThat(result.getData().getEmail()).isNull();
						assertThat(result.getData().getTitleZhHk()).isNull();
						assertThat(result.getData().getAddressZhCn()).isNull();
						
						verify(contactMapper).selectOne(any(LambdaQueryWrapper.class));
						verify(myRedisTemplate).set(eq(cacheKey), any(Contact.class), anyLong(), any());
				}
				
				@Test
				void shouldConvertAllLocaleFields_whenMappingToAdminVo() {
						Contact contact = createContact(userId);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(contact);
						
						ContactVo vo = contactService.getContact(userId).getData();
						
						assertThat(vo.getDisplayName()).isEqualTo(contact.getDisplayName());
						assertThat(vo.getTitle()).isEqualTo(contact.getTitle());
						assertThat(vo.getTitleZhHk()).isEqualTo(contact.getTitleZhHk());
						assertThat(vo.getTitleZhCn()).isEqualTo(contact.getTitleZhCn());
						assertThat(vo.getEmail()).isEqualTo(contact.getEmail());
						assertThat(vo.getPhone()).isEqualTo(contact.getPhone());
						assertThat(vo.getAddress()).isEqualTo(contact.getAddress());
						assertThat(vo.getAddressZhHk()).isEqualTo(contact.getAddressZhHk());
						assertThat(vo.getAddressZhCn()).isEqualTo(contact.getAddressZhCn());
						assertThat(vo.getSocialLinks()).isEqualTo(contact.getSocialLinks());
						assertThat(vo.getPublicMap()).isEqualTo(contact.getPublicMap());
						assertThat(vo.getCreateTime()).isEqualTo(contact.getCreateTime());
						assertThat(vo.getUpdateTime()).isEqualTo(contact.getUpdateTime());
				}
		}
		
		@Nested
		class UpdateContact {
				
				@Test
				void shouldInsert_whenContactNotExists() {
						ContactDto dto = createContactDto();
						
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
						when(contactMapper.insert(any(Contact.class))).thenReturn(1);
						
						BaseVo<Void> result = contactService.updateContact(userId, dto);
						
						assertThat(result.getIsSuccess()).isTrue();
						
						ArgumentCaptor<Contact> captor = ArgumentCaptor.forClass(Contact.class);
						verify(contactMapper).insert(captor.capture());
						Contact captured = captor.getValue();
						assertThat(captured.getUserId()).isEqualTo(userId);
						assertThat(captured.getDisplayName()).isEqualTo("Felix Siu");
						assertThat(captured.getEmail()).isEqualTo("felix@example.com");
						assertThat(captured.getTitleZhHk()).isEqualTo("全端工程師");
						assertThat(captured.getTitleZhCn()).isEqualTo("全栈工程师");
						assertThat(captured.getAddressZhHk()).isEqualTo("中國香港");
						assertThat(captured.getAddressZhCn()).isEqualTo("中国香港");
						
						verify(contactMapper, never()).updateById(any(Contact.class));
						verify(myRedisTemplate).delete(CacheKeys.contact(userId));
						verify(myRedisTemplate, times(1)).delete(anyString());
				}
				
				@Test
				void shouldUpdate_whenContactExists() {
						Contact existingContact = createContact(userId);
						ContactDto dto = createContactDto();
						dto.setDisplayName("Updated Name");
						dto.setEmail("updated@example.com");
						dto.setTitleZhHk("更新職稱");
						dto.setAddressZhCn("更新地址");
						
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingContact);
						when(contactMapper.updateById(any(Contact.class))).thenReturn(1);
						
						BaseVo<Void> result = contactService.updateContact(userId, dto);
						
						assertThat(result.getIsSuccess()).isTrue();
						
						ArgumentCaptor<Contact> captor = ArgumentCaptor.forClass(Contact.class);
						verify(contactMapper).updateById(captor.capture());
						Contact captured = captor.getValue();
						assertThat(captured.getId()).isEqualTo(1);
						assertThat(captured.getUserId()).isEqualTo(userId);
						assertThat(captured.getDisplayName()).isEqualTo("Updated Name");
						assertThat(captured.getEmail()).isEqualTo("updated@example.com");
						assertThat(captured.getTitleZhHk()).isEqualTo("更新職稱");
						assertThat(captured.getAddressZhCn()).isEqualTo("更新地址");
						
						verify(contactMapper, never()).insert(any(Contact.class));
						verify(myRedisTemplate).delete(CacheKeys.contact(userId));
						verify(myRedisTemplate, times(1)).delete(anyString());
				}
				
				@Test
				void shouldThrowException_whenDtoIsNull() {
						assertThatThrownBy(() -> contactService.updateContact(userId, null))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.MISSING_PARAM.getCode());
						
						verify(contactMapper, never()).selectOne(any(LambdaQueryWrapper.class));
						verify(contactMapper, never()).insert(any(Contact.class));
						verify(contactMapper, never()).updateById(any(Contact.class));
						verify(myRedisTemplate, never()).delete(anyString());
				}
				
				@Test
				void shouldThrowException_whenInsertFails() {
						ContactDto dto = createContactDto();
						
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
						when(contactMapper.insert(any(Contact.class))).thenReturn(0);
						
						assertThatThrownBy(() -> contactService.updateContact(userId, dto))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.CONTENT_UNCHANGED.getCode());
						
						verify(contactMapper).insert(any(Contact.class));
						verify(contactMapper, never()).updateById(any(Contact.class));
						verify(myRedisTemplate, never()).delete(anyString());
				}
				
				@Test
				void shouldThrowException_whenUpdateFails() {
						Contact existingContact = createContact(userId);
						ContactDto dto = createContactDto();
						
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingContact);
						when(contactMapper.updateById(any(Contact.class))).thenReturn(0);
						
						assertThatThrownBy(() -> contactService.updateContact(userId, dto))
										.isInstanceOf(BusinessException.class)
										.extracting(ex -> ((BusinessException) ex).getCode())
										.isEqualTo(ErrorMap.CONTENT_UNCHANGED.getCode());
						
						verify(contactMapper).updateById(any(Contact.class));
						verify(contactMapper, never()).insert(any(Contact.class));
						verify(myRedisTemplate, never()).delete(anyString());
				}
				
				@Test
				void shouldConvertAllLocaleFields_whenMappingFromDto() {
						ContactDto dto = createContactDto();
						
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
						when(contactMapper.insert(any(Contact.class))).thenReturn(1);
						
						contactService.updateContact(userId, dto);
						
						ArgumentCaptor<Contact> captor = ArgumentCaptor.forClass(Contact.class);
						verify(contactMapper).insert(captor.capture());
						Contact entity = captor.getValue();
						
						assertThat(entity.getUserId()).isEqualTo(userId);
						assertThat(entity.getDisplayName()).isEqualTo(dto.getDisplayName());
						assertThat(entity.getTitle()).isEqualTo(dto.getTitle());
						assertThat(entity.getTitleZhHk()).isEqualTo(dto.getTitleZhHk());
						assertThat(entity.getTitleZhCn()).isEqualTo(dto.getTitleZhCn());
						assertThat(entity.getEmail()).isEqualTo(dto.getEmail());
						assertThat(entity.getPhone()).isEqualTo(dto.getPhone());
						assertThat(entity.getAddress()).isEqualTo(dto.getAddress());
						assertThat(entity.getAddressZhHk()).isEqualTo(dto.getAddressZhHk());
						assertThat(entity.getAddressZhCn()).isEqualTo(dto.getAddressZhCn());
						assertThat(entity.getSocialLinks()).isEqualTo(dto.getSocialLinks());
						assertThat(entity.getPublicMap()).isEqualTo(dto.getPublicMap());
				}
		}
		
		@Nested
		class GetContactForPublicApi {
				
				@Test
				void shouldReturnFromEntityCache_whenCacheExists() {
						Contact mockCached = createContact(userId);
						String cacheKey = CacheKeys.contact(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(mockCached);
						
						BaseVo<ContactPublicVo> result = contactService.getContactForPublicApi(userId);
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(result.getData().getEmail()).isEqualTo("felix@example.com");
						verify(contactMapper, never()).selectOne(any(LambdaQueryWrapper.class));
						verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
				}
				
				@Test
				void shouldFilterByPublicMap_andOmitAdminFields() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						Contact mockContact = createContact(userId);
						String cacheKey = CacheKeys.contact(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mockContact);
						
						BaseVo<ContactPublicVo> result = contactService.getContactForPublicApi(userId);
						ContactPublicVo vo = result.getData();
						
						assertThat(result.getIsSuccess()).isTrue();
						assertThat(vo.getEmail()).isEqualTo("felix@example.com");
						assertThat(vo.getPhone()).isNull();
						assertThat(vo.getDisplayName()).isNull();
						assertThat(vo.getTitle()).isNull();
						assertThat(vo.getAddress()).isNull();
						assertThat(vo.getSocialLinks()).containsEntry("github", "https://github.com/felixsiu");
						assertThat(vo.getSocialLinks()).containsEntry("linkedin", "https://linkedin.com/in/felixsiu");
						
						verify(myRedisTemplate).set(eq(cacheKey), any(Contact.class), anyLong(), any());
				}
				
				@Test
				void shouldSelectZhHkTitleAndAddress_whenLocaleIsZhHkAndPublic() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
						Contact mockContact = createContact(userId);
						mockContact.getPublicMap().put("title", true);
						mockContact.getPublicMap().put("address", true);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mockContact);
						
						ContactPublicVo vo = contactService.getContactForPublicApi(userId).getData();
						
						assertThat(vo.getTitle()).isEqualTo("全端工程師");
						assertThat(vo.getAddress()).isEqualTo("中國香港");
				}
				
				@Test
				void shouldSelectZhCnTitleAndAddress_whenLocaleIsZhCnAndPublic() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_CN);
						Contact mockContact = createContact(userId);
						mockContact.getPublicMap().put("title", true);
						mockContact.getPublicMap().put("address", true);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mockContact);
						
						ContactPublicVo vo = contactService.getContactForPublicApi(userId).getData();
						
						assertThat(vo.getTitle()).isEqualTo("全栈工程师");
						assertThat(vo.getAddress()).isEqualTo("中国香港");
				}
				
				@Test
				void shouldFallbackToDefaultTitleAndAddress_whenTranslationMissing() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
						Contact mockContact = createContact(userId);
						mockContact.setTitleZhHk(null);
						mockContact.setAddressZhHk("  ");
						mockContact.getPublicMap().put("title", true);
						mockContact.getPublicMap().put("address", true);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mockContact);
						
						ContactPublicVo vo = contactService.getContactForPublicApi(userId).getData();
						
						assertThat(vo.getTitle()).isEqualTo("Full-Stack Developer");
						assertThat(vo.getAddress()).isEqualTo("Hong Kong, China");
				}
				
				@Test
				void shouldUseDefaultTitleAndAddress_whenLocaleIsEnAndPublic() {
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						Contact mockContact = createContact(userId);
						mockContact.getPublicMap().put("title", true);
						mockContact.getPublicMap().put("address", true);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mockContact);
						
						ContactPublicVo vo = contactService.getContactForPublicApi(userId).getData();
						
						assertThat(vo.getTitle()).isEqualTo("Full-Stack Developer");
						assertThat(vo.getAddress()).isEqualTo("Hong Kong, China");
				}
				
				@Test
				void shouldNullLocalizedFields_whenPublicMapOffEvenIfLocaleMatched() {
						LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
						Contact mockContact = createContact(userId);
						mockContact.getPublicMap().put("title", false);
						mockContact.getPublicMap().put("address", false);
						
						when(myRedisTemplate.get(anyString(), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mockContact);
						
						ContactPublicVo vo = contactService.getContactForPublicApi(userId).getData();
						
						assertThat(vo.getTitle()).isNull();
						assertThat(vo.getAddress()).isNull();
				}
				
				@Test
				void shouldNullSocialLink_whenPublicMapOff() {
						Contact mockContact = createContact(userId);
						mockContact.getPublicMap().put("github", false);
						mockContact.getPublicMap().put("linkedin", true);
						String cacheKey = CacheKeys.contact(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mockContact);
						
						ContactPublicVo vo = contactService.getContactForPublicApi(userId).getData();
						
						assertThat(vo.getSocialLinks().get("github")).isNull();
						assertThat(vo.getSocialLinks().get("linkedin")).isEqualTo("https://linkedin.com/in/felixsiu");
						assertThat(mockContact.getSocialLinks().get("github")).isEqualTo("https://github.com/felixsiu");
				}
				
				@Test
				void shouldNotNpe_whenPublicMapKeysMissing() {
						Contact mockContact = createContact(userId);
						mockContact.setPublicMap(new HashMap<>());
						String cacheKey = CacheKeys.contact(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mockContact);
						
						ContactPublicVo vo = contactService.getContactForPublicApi(userId).getData();
						
						assertThat(vo.getEmail()).isNull();
						assertThat(vo.getPhone()).isNull();
						assertThat(vo.getDisplayName()).isNull();
						assertThat(vo.getTitle()).isNull();
						assertThat(vo.getAddress()).isNull();
						assertThat(vo.getSocialLinks().get("github")).isNull();
						assertThat(vo.getSocialLinks().get("linkedin")).isNull();
				}
				
				@Test
				void shouldNotNpe_whenPublicMapAndSocialLinksNull() {
						Contact mockContact = new Contact();
						mockContact.setUserId(userId);
						mockContact.setEmail("felix@example.com");
						String cacheKey = CacheKeys.contact(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mockContact);
						
						ContactPublicVo vo = contactService.getContactForPublicApi(userId).getData();
						
						assertThat(vo.getEmail()).isNull();
						assertThat(vo.getSocialLinks()).isNotNull();
						assertThat(vo.getSocialLinks().get("github")).isNull();
						assertThat(vo.getSocialLinks().get("linkedin")).isNull();
				}
				
				@Test
				void shouldReturnEmptyFilteredVo_whenContactNotFound() {
						String cacheKey = CacheKeys.contact(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(null);
						when(contactMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
						
						ContactPublicVo vo = contactService.getContactForPublicApi(userId).getData();
						
						assertThat(vo).isNotNull();
						assertThat(vo.getEmail()).isNull();
						assertThat(vo.getPhone()).isNull();
						assertThat(vo.getTitle()).isNull();
						assertThat(vo.getAddress()).isNull();
						assertThat(vo.getSocialLinks()).isNotNull();
						verify(myRedisTemplate).set(eq(cacheKey), any(Contact.class), anyLong(), any());
				}
				
				@Test
				void shouldProjectPerLocale_fromSameEntityCache() {
						Contact mockCached = createContact(userId);
						mockCached.getPublicMap().put("title", true);
						mockCached.getPublicMap().put("address", true);
						String cacheKey = CacheKeys.contact(userId);
						
						when(myRedisTemplate.get(eq(cacheKey), any())).thenReturn(mockCached);
						
						LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
						ContactPublicVo zhHk = contactService.getContactForPublicApi(userId).getData();
						
						LocaleContextHolder.setLocale(SupportedLocale.EN);
						ContactPublicVo en = contactService.getContactForPublicApi(userId).getData();
						
						assertThat(zhHk.getTitle()).isEqualTo("全端工程師");
						assertThat(zhHk.getAddress()).isEqualTo("中國香港");
						assertThat(en.getTitle()).isEqualTo("Full-Stack Developer");
						assertThat(en.getAddress()).isEqualTo("Hong Kong, China");
						
						verify(myRedisTemplate, times(2)).get(eq(cacheKey), any());
						verify(contactMapper, never()).selectOne(any(LambdaQueryWrapper.class));
						verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
				}
		}
}
