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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ContactMessageService {
		@Autowired
		private ContactMessageBaseService contactMessageBaseService;
		@Autowired
		private MailProperties mailProperties;
		@Autowired
		private JavaMailSender javaMailSender;
		@Autowired
		private MyRedisTemplate myRedisTemplate;
		@Autowired
		private ContactBaseService contactBaseService;
		
		
		/**
		 * post a new message
		 *
		 * @param userId    user id
		 * @param userAgent user agent
		 * @param dto       ContactMessageDto from front-end
		 * @return CoolDownVo
		 */
		public BaseVo<CoolDownVo> postMessage(
						String userId,
						String userAgent,
						ContactMessageDto dto
		) {
				final long CACHE_TTL = 60;
				final TimeUnit CACHE_TTL_UNIT = TimeUnit.SECONDS;
				String cacheKey = CacheKeys.contactMessage(dto.email());
				
				if (StringUtils.hasText(dto.website())) {
						myRedisTemplate.set(cacheKey, "1", CACHE_TTL, CACHE_TTL_UNIT);
						
						CoolDownVo coolDownVo = new CoolDownVo();
						coolDownVo.setCd(60);
						
						return BaseVo.success(coolDownVo, null);
				}
				
				Long ttl = myRedisTemplate.getExpire(cacheKey, CACHE_TTL_UNIT);
				if (ttl != null && ttl > 0) {
						CoolDownVo vo = new CoolDownVo();
						vo.setCd(ttl);
						throw new BusinessException(ErrorMap.RATE_LIMITED, vo);
				}
				
				ContactMessage entity = new ContactMessage();
				entity.setUserId(userId);
				entity.setName(dto.name());
				entity.setEmail(dto.email());
				entity.setSubject(dto.subject());
				entity.setMessage(dto.message());
				entity.setStatus("NEW");
				entity.setNotifyStatus(EmailNotifyStatusMap.PENDING.getName());
				entity.setUserAgent(userAgent);
				
				boolean insertSuccess = contactMessageBaseService.insert(entity);
				if (!insertSuccess) {
						throw new BusinessException(ErrorMap.CREATE_FAILED);
				}
				
				Contact contact = contactBaseService.selectOne(userId);
				String toEmail = contact == null || contact.getEmail() == null ? mailProperties.getFrom() : contact.getEmail();
				
				SimpleMailMessage mailMessage = getMailMessage(toEmail, dto.name(), dto.subject(), dto.message(), dto.email());
				try {
						javaMailSender.send(mailMessage);
						contactMessageBaseService.updateNotifyStatusById(entity.getId(), EmailNotifyStatusMap.SENT.getName());
				} catch (MailException e) {
						log.error("Failed to send email notification, userId={}", userId, e);
						
						contactMessageBaseService.updateNotifyStatusById(entity.getId(), EmailNotifyStatusMap.FAILED.getName());
				}
				
				myRedisTemplate.set(cacheKey, "1", CACHE_TTL, CACHE_TTL_UNIT);
				
				CoolDownVo coolDownVo = new CoolDownVo();
				coolDownVo.setCd(60);
				
				return BaseVo.success(coolDownVo, null);
		}
		
		private SimpleMailMessage getMailMessage(String toEmail, String name, String subject, String message, String replyTo) {
				SimpleMailMessage mailMessage = new SimpleMailMessage();
				mailMessage.setFrom(mailProperties.getFrom());
				mailMessage.setTo(toEmail);
				mailMessage.setReplyTo(replyTo);
				
				boolean hasSubject = StringUtils.hasText(subject);
				mailMessage.setSubject(hasSubject
								? "New contact message from " + name + ": " + subject
								: "New contact message from " + name);
				
				String submittedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
				StringBuilder body = new StringBuilder();
				body.append("You received a new contact message.\n\n");
				body.append("Name: ").append(name).append('\n');
				body.append("Email: ").append(replyTo).append('\n');
				if (hasSubject) {
						body.append("Subject: ").append(subject).append('\n');
				}
				body.append("Submitted at: ").append(submittedAt).append('\n');
				body.append('\n');
				body.append("Message:\n").append(message).append('\n');
				mailMessage.setText(body.toString());
				
				return mailMessage;
		}
}
