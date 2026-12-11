package com.felixsiu.resume.service;

import com.felixsiu.resume.config.MailProperties;
import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.model.EmailNotifyStatusMap;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.dto.ContactMessageDto;
import com.felixsiu.resume.model.entity.Contact;
import com.felixsiu.resume.model.entity.ContactMessage;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.model.vo.CoolDownVo;
import com.felixsiu.resume.service.contact.ContactBaseService;
import com.felixsiu.resume.service.contactmessage.ContactMessageBaseService;
import com.felixsiu.resume.utils.CacheKeys;
import com.felixsiu.resume.utils.MyRedisTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContactMessageServiceTest {

		@Mock
		private ContactMessageBaseService contactMessageBaseService;

		@Mock
		private MailProperties mailProperties;

		@Mock
		private JavaMailSender javaMailSender;

		@Mock
		private MyRedisTemplate myRedisTemplate;

		@Mock
		private ContactBaseService contactBaseService;

		@InjectMocks
		private ContactMessageService contactMessageService;

		private final String userId = "owner-user-1";
		private final String userAgent = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) Chrome/158.0.0.0";
		private final String visitorEmail = "visitor@example.com";
		private final String ownerEmail = "owner@example.com";
		private final String fallbackFrom = "noreply@example.com";
		private String cacheKey;

		@BeforeEach
		void setUp() {
				cacheKey = CacheKeys.contactMessage(visitorEmail);
		}

		private ContactMessageDto dto(String website, String subject) {
				return new ContactMessageDto(
								"Felix",
								visitorEmail,
								subject,
								"Hello, I would like to connect with you.",
								website
				);
		}

		private void stubInsertAssignsId(int id) {
				when(contactMessageBaseService.insert(any(ContactMessage.class))).thenAnswer(invocation -> {
						ContactMessage entity = invocation.getArgument(0);
						entity.setId(id);
						return true;
				});
		}

		// ============================================================
		// KAN-54: honeypot / rate limit / write DB
		// ============================================================

		@Test
		void postMessage_shouldFakeSuccessWithoutPersistOrMail_whenHoneypotFilled() {
				BaseVo<CoolDownVo> result = contactMessageService.postMessage(
								userId, userAgent, dto("https://spam.example", "Hi")
				);

				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData().getCd()).isEqualTo(60L);

				verify(myRedisTemplate).set(eq(cacheKey), eq("1"), eq(60L), eq(TimeUnit.SECONDS));
				verify(contactMessageBaseService, never()).insert(any());
				verify(javaMailSender, never()).send(any(SimpleMailMessage.class));
				verify(contactMessageBaseService, never()).updateNotifyStatusById(any(), anyString());
				verify(myRedisTemplate, never()).getExpire(anyString(), any());
		}

		@Test
		void postMessage_shouldProceed_whenWebsiteBlankOrNull() {
				when(myRedisTemplate.getExpire(cacheKey, TimeUnit.SECONDS)).thenReturn(-1L);
				stubInsertAssignsId(10);
				when(contactBaseService.selectOne(userId)).thenReturn(contactWithEmail(ownerEmail));
				when(mailProperties.getFrom()).thenReturn(fallbackFrom);

				BaseVo<CoolDownVo> blankWebsite = contactMessageService.postMessage(
								userId, userAgent, dto("", "Subject")
				);
				assertThat(blankWebsite.getIsSuccess()).isTrue();

				BaseVo<CoolDownVo> nullWebsite = contactMessageService.postMessage(
								userId, userAgent, dto(null, "Subject")
				);
				assertThat(nullWebsite.getIsSuccess()).isTrue();

				verify(contactMessageBaseService, times(2)).insert(any(ContactMessage.class));
				verify(javaMailSender, times(2)).send(any(SimpleMailMessage.class));
		}

		@Test
		void postMessage_shouldThrowRateLimited_whenCooldownActive() {
				when(myRedisTemplate.getExpire(cacheKey, TimeUnit.SECONDS)).thenReturn(42L);

				assertThatThrownBy(() -> contactMessageService.postMessage(
								userId, userAgent, dto(null, "Hi")
				))
								.isInstanceOf(BusinessException.class)
								.satisfies(ex -> {
										BusinessException be = (BusinessException) ex;
										assertThat(be.getCode()).isEqualTo(ErrorMap.RATE_LIMITED.getCode());
										assertThat(be.getData()).isInstanceOf(CoolDownVo.class);
										assertThat(((CoolDownVo) be.getData()).getCd()).isEqualTo(42L);
								});

				verify(contactMessageBaseService, never()).insert(any());
				verify(javaMailSender, never()).send(any(SimpleMailMessage.class));
				verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
		}

		@Test
		void postMessage_shouldInsertPendingThenSucceed_whenValid() {
				when(myRedisTemplate.getExpire(cacheKey, TimeUnit.SECONDS)).thenReturn(-1L);
				stubInsertAssignsId(7);
				when(contactBaseService.selectOne(userId)).thenReturn(contactWithEmail(ownerEmail));
				when(mailProperties.getFrom()).thenReturn(fallbackFrom);

				BaseVo<CoolDownVo> result = contactMessageService.postMessage(
								userId, userAgent, dto(null, "Collaboration")
				);

				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData().getCd()).isEqualTo(60L);

				ArgumentCaptor<ContactMessage> entityCaptor = ArgumentCaptor.forClass(ContactMessage.class);
				verify(contactMessageBaseService).insert(entityCaptor.capture());
				ContactMessage saved = entityCaptor.getValue();
				assertThat(saved.getUserId()).isEqualTo(userId);
				assertThat(saved.getName()).isEqualTo("Felix");
				assertThat(saved.getEmail()).isEqualTo(visitorEmail);
				assertThat(saved.getSubject()).isEqualTo("Collaboration");
				assertThat(saved.getMessage()).isEqualTo("Hello, I would like to connect with you.");
				assertThat(saved.getStatus()).isEqualTo("NEW");
				assertThat(saved.getNotifyStatus()).isEqualTo(EmailNotifyStatusMap.PENDING.getName());
				assertThat(saved.getUserAgent()).isEqualTo(userAgent);

				verify(contactMessageBaseService).updateNotifyStatusById(7, EmailNotifyStatusMap.SENT.getName());
				verify(myRedisTemplate).set(eq(cacheKey), eq("1"), eq(60L), eq(TimeUnit.SECONDS));
		}

		@Test
		void postMessage_shouldThrowCreateFailed_whenInsertFails() {
				when(myRedisTemplate.getExpire(cacheKey, TimeUnit.SECONDS)).thenReturn(-1L);
				when(contactMessageBaseService.insert(any(ContactMessage.class))).thenReturn(false);

				assertThatThrownBy(() -> contactMessageService.postMessage(
								userId, userAgent, dto(null, "Hi")
				))
								.isInstanceOf(BusinessException.class)
								.satisfies(ex -> {
										BusinessException be = (BusinessException) ex;
										assertThat(be.getCode()).isEqualTo(ErrorMap.CREATE_FAILED.getCode());
								});

				verify(javaMailSender, never()).send(any(SimpleMailMessage.class));
				verify(myRedisTemplate, never()).set(anyString(), any(), anyLong(), any());
		}

		// ============================================================
		// KAN-55: notify email / fallback / failure handling
		// ============================================================

		@Test
		void postMessage_shouldMailOwnerContactEmail_withReplyToAndBody() {
				when(myRedisTemplate.getExpire(cacheKey, TimeUnit.SECONDS)).thenReturn(-1L);
				stubInsertAssignsId(3);
				when(contactBaseService.selectOne(userId)).thenReturn(contactWithEmail(ownerEmail));
				when(mailProperties.getFrom()).thenReturn(fallbackFrom);

				contactMessageService.postMessage(userId, userAgent, dto(null, "Project idea"));

				ArgumentCaptor<SimpleMailMessage> mailCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
				verify(javaMailSender).send(mailCaptor.capture());
				SimpleMailMessage mail = mailCaptor.getValue();

				assertThat(mail.getFrom()).isEqualTo(fallbackFrom);
				assertThat(mail.getTo()).containsExactly(ownerEmail);
				assertThat(mail.getReplyTo()).isEqualTo(visitorEmail);
				assertThat(mail.getSubject()).isEqualTo("New contact message from Felix: Project idea");
				assertThat(mail.getText())
								.contains("Name: Felix")
								.contains("Email: " + visitorEmail)
								.contains("Subject: Project idea")
								.contains("Submitted at:")
								.contains("Message:")
								.contains("Hello, I would like to connect with you.");
		}

		@Test
		void postMessage_shouldOmitSubjectInMail_whenSubjectNull() {
				when(myRedisTemplate.getExpire(cacheKey, TimeUnit.SECONDS)).thenReturn(-1L);
				stubInsertAssignsId(4);
				when(contactBaseService.selectOne(userId)).thenReturn(contactWithEmail(ownerEmail));
				when(mailProperties.getFrom()).thenReturn(fallbackFrom);

				contactMessageService.postMessage(userId, userAgent, dto(null, null));

				ArgumentCaptor<SimpleMailMessage> mailCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
				verify(javaMailSender).send(mailCaptor.capture());
				SimpleMailMessage mail = mailCaptor.getValue();

				assertThat(mail.getSubject()).isEqualTo("New contact message from Felix");
				assertThat(mail.getText()).doesNotContain("Subject:");
				assertThat(mail.getSubject()).doesNotContain("null");
		}

		@Test
		void postMessage_shouldFallbackToMailFrom_whenContactMissing() {
				when(myRedisTemplate.getExpire(cacheKey, TimeUnit.SECONDS)).thenReturn(-1L);
				stubInsertAssignsId(5);
				when(contactBaseService.selectOne(userId)).thenReturn(null);
				when(mailProperties.getFrom()).thenReturn(fallbackFrom);

				contactMessageService.postMessage(userId, userAgent, dto(null, "Hi"));

				ArgumentCaptor<SimpleMailMessage> mailCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
				verify(javaMailSender).send(mailCaptor.capture());
				assertThat(mailCaptor.getValue().getTo()).containsExactly(fallbackFrom);
		}

		@Test
		void postMessage_shouldFallbackToMailFrom_whenContactEmailNull() {
				when(myRedisTemplate.getExpire(cacheKey, TimeUnit.SECONDS)).thenReturn(-1L);
				stubInsertAssignsId(6);
				when(contactBaseService.selectOne(userId)).thenReturn(contactWithEmail(null));
				when(mailProperties.getFrom()).thenReturn(fallbackFrom);

				contactMessageService.postMessage(userId, userAgent, dto(null, "Hi"));

				ArgumentCaptor<SimpleMailMessage> mailCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
				verify(javaMailSender).send(mailCaptor.capture());
				assertThat(mailCaptor.getValue().getTo()).containsExactly(fallbackFrom);
		}

		@Test
		void postMessage_shouldStillSucceedAndMarkFailed_whenMailThrows() {
				when(myRedisTemplate.getExpire(cacheKey, TimeUnit.SECONDS)).thenReturn(-1L);
				stubInsertAssignsId(8);
				when(contactBaseService.selectOne(userId)).thenReturn(contactWithEmail(ownerEmail));
				when(mailProperties.getFrom()).thenReturn(fallbackFrom);
				doThrow(new MailSendException("smtp down")).when(javaMailSender).send(any(SimpleMailMessage.class));

				BaseVo<CoolDownVo> result = contactMessageService.postMessage(
								userId, userAgent, dto(null, "Hi")
				);

				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData().getCd()).isEqualTo(60L);

				verify(contactMessageBaseService).insert(any(ContactMessage.class));
				verify(contactMessageBaseService).updateNotifyStatusById(8, EmailNotifyStatusMap.FAILED.getName());
				verify(contactMessageBaseService, never()).updateNotifyStatusById(eq(8), eq(EmailNotifyStatusMap.SENT.getName()));
				verify(myRedisTemplate).set(eq(cacheKey), eq("1"), eq(60L), eq(TimeUnit.SECONDS));
		}

		private Contact contactWithEmail(String email) {
				Contact contact = new Contact();
				contact.setUserId(userId);
				contact.setEmail(email);
				return contact;
		}
}
