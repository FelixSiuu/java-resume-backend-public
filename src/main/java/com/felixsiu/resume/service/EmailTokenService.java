package com.felixsiu.resume.service;

import com.felixsiu.resume.config.MailProperties;
import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.i18n.LocaleMessageResolver;
import com.felixsiu.resume.model.EmailTokenMap;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.entity.EmailToken;
import com.felixsiu.resume.service.emailtoken.EmailTokenBaseService;
import com.felixsiu.resume.utils.EmailTokenUtil;
import com.felixsiu.resume.utils.Sha256Hex;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.security.NoSuchAlgorithmException;

@Slf4j
@Service
public class EmailTokenService {
		@Autowired
		private EmailTokenBaseService emailTokenBaseService;
		@Autowired
		private MailProperties mailProperties;
		@Autowired
		private JavaMailSender javaMailSender;
		@Autowired
		private LocaleMessageResolver localeMessageResolver;
		
		private static final String MAIL_VERIFY_SUBJECT = "MAIL_VERIFY_SUBJECT";
		private static final String MAIL_VERIFY_BODY = "MAIL_VERIFY_BODY";
		private static final String MAIL_RESET_SUBJECT = "MAIL_RESET_SUBJECT";
		private static final String MAIL_RESET_BODY = "MAIL_RESET_BODY";
		private static final String MAIL_DELETE_SUBJECT = "MAIL_DELETE_SUBJECT";
		private static final String MAIL_DELETE_BODY = "MAIL_DELETE_BODY";
		
		/**
		 * find valid token hash (reset, verify, delete)
		 *
		 * @param rawToken      raw token
		 * @param emailTokenMap enum EmailTokenMap
		 * @return EmailToken
		 */
		public EmailToken findValidEmailToken(String rawToken, EmailTokenMap emailTokenMap) {
				if (!StringUtils.hasText(rawToken)) {
						throw new BusinessException(ErrorMap.TOKEN_EMPTY);
				}
				
				try {
						String tokenHash = Sha256Hex.toHexString(rawToken);
						
						EmailToken validTokenHash = emailTokenBaseService.findByValidHash(
										tokenHash,
										emailTokenMap.getName()
						);
						
						if (validTokenHash == null) {
								throw new BusinessException(ErrorMap.INVALID_TOKEN);
						}
						
						return validTokenHash;
						
				} catch (NoSuchAlgorithmException e) {
						throw new BusinessException(ErrorMap.INVALID_TOKEN);
				}
		}
		
		/**
		 * call JavaMailSender send email ( email verify & reset password & delete account )
		 *
		 * @param toEmail receiver
		 * @param userId  user id
		 */
		public void sendVerifyTokenEmail(String toEmail, String userId, EmailTokenMap emailTokenMap) {
				String purpose = emailTokenMap.getName();
				int unusedTokenCount = emailTokenBaseService.revokeUnusedByUserId(userId, purpose);
				log.info("clean up unused token count: {}", unusedTokenCount);
				
				SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
				
				try {
						String rawEmailToken;
						switch (emailTokenMap) {
								case DELETE:
										rawEmailToken = EmailTokenUtil.generateShortCode(6);
										break;
								default:
										rawEmailToken = EmailTokenUtil.generate();
						}
						String tokenHash = Sha256Hex.toHexString(rawEmailToken);
						
						boolean insertSuccess = emailTokenBaseService.insert(tokenHash, toEmail, userId, purpose);
						
						if (!insertSuccess) {
								throw new BusinessException(ErrorMap.EMAIL_CODE_FAILED);
						}
						
						String text, subject;
						Integer expiresInMinutes = EmailTokenBaseService.tokenExpiresInMinutes;
						switch (emailTokenMap) {
								case VERIFY:
										subject = localeMessageResolver.resolve(MAIL_VERIFY_SUBJECT);
										text = localeMessageResolver.resolve(
														MAIL_VERIFY_BODY,
														new Object[]{frontendLink("/verify-email", rawEmailToken), expiresInMinutes}
										);
										break;
								case RESET:
										subject = localeMessageResolver.resolve(MAIL_RESET_SUBJECT);
										text = localeMessageResolver.resolve(
														MAIL_RESET_BODY,
														new Object[]{frontendLink("/reset-password", rawEmailToken), expiresInMinutes}
										);
										break;
								case DELETE:
										subject = localeMessageResolver.resolve(MAIL_DELETE_SUBJECT);
										text = localeMessageResolver.resolve(
														MAIL_DELETE_BODY,
														new Object[]{rawEmailToken, expiresInMinutes}
										);
										break;
								default:
										subject = "";
										text = "";
						}
						
						simpleMailMessage.setFrom(mailProperties.getFrom());
						simpleMailMessage.setSubject(subject);
						simpleMailMessage.setTo(toEmail);
						simpleMailMessage.setText(text);
						
						javaMailSender.send(simpleMailMessage);
						
				} catch (NoSuchAlgorithmException e) {
						throw new BusinessException(ErrorMap.EMAIL_CODE_FAILED);
				}
		}
		
		/**
		 * {@code {frontendBaseUrl}/{lang}{path}?token=}，lang 取當前請求語系。
		 */
		private String frontendLink(String path, String rawToken) {
				String localeTag = LocaleContextHolder.getLocale().toLanguageTag();
				return frontendBaseUrl() + "/" + localeTag + path + "?token=" + rawToken;
		}
		
		private String frontendBaseUrl() {
				String baseUrl = mailProperties.getFrontendBaseUrl();
				if (baseUrl != null && baseUrl.endsWith("/")) {
						return baseUrl.substring(0, baseUrl.length() - 1);
				}
				return baseUrl;
		}
}
