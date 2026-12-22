package com.felixsiu.resume.service;

import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.i18n.LocaleMessageResolver;
import com.felixsiu.resume.model.EmailTokenMap;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.model.dto.ChangePasswordDto;
import com.felixsiu.resume.model.dto.DeleteAccountDto;
import com.felixsiu.resume.model.dto.EmailDto;
import com.felixsiu.resume.model.entity.EmailToken;
import com.felixsiu.resume.model.entity.User;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.model.vo.EmailVo;
import com.felixsiu.resume.service.account.AccountBaseService;
import com.felixsiu.resume.service.emailtoken.EmailTokenBaseService;
import com.felixsiu.resume.utils.CacheKeys;
import com.felixsiu.resume.utils.MyRedisTemplate;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {
		@Mock
		private AccountBaseService accountBaseService;
		@Mock
		private BCryptPasswordEncoder passwordEncoder;
		@Mock
		private AuthService authService;
		@Mock
		private EmailTokenService emailTokenService;
		@Mock
		private EmailTokenBaseService emailTokenBaseService;
		@Mock
		private MyRedisTemplate myRedisTemplate;
		@Mock
		private HttpServletResponse response;
		@Mock
		private LocaleMessageResolver localeMessageResolver;
		@InjectMocks
		private AccountService accountService;
		
		private static final String PENDING_EN =
						"We have sent a verification link to your email address. Please check your inbox (and spam folder).";
		private static final String BIND_EN = "For your account security, please bind your email address.";
		private static final String VERIFY_EN = "Please verify your email address.";
		private static final String VERIFIED_EN = "This email address is already verified.";
		private static final String VERIFIED_ZH_HK = "此電子郵箱已驗證。";
		private static final String VERIFIED_ZH_CN = "此电子邮箱已验证。";
		private static final String PENDING_ZH_HK = "我們已將驗證連結寄到你的電子郵箱。請檢查收件匣（及垃圾郵件匣）。";
		private static final String PENDING_ZH_CN = "我们已将验证链接寄到你的电子邮箱。请检查收件箱（及垃圾邮件箱）。";
		
		private final EmailTokenMap purposeVerifyEmail = EmailTokenMap.VERIFY;
		private final EmailTokenMap purposeDelete = EmailTokenMap.DELETE;
		
		private User createUser(String id, String username, String encodedPassword) {
				User user = new User();
				user.setId(id);
				user.setUsername(username);
				user.setPassword(encodedPassword);
				return user;
		}
		
		private EmailToken createDeleteToken(String tokenHash, String userId, String email) {
				EmailToken token = new EmailToken();
				token.setTokenHash(tokenHash);
				token.setUserId(userId);
				token.setEmail(email);
				token.setPurpose(purposeDelete.getName());
				return token;
		}
		
		// ============================================================
		// deleteAccount
		// ============================================================
		
		@Test
		void deleteAccount_shouldSuccess_markUsedClearCacheAndRevokeTokens() {
				String userId = "uuid-123";
				String email = "felix@example.com";
				String code = "Ab12Cd";
				String tokenHash = "hash-delete";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(email);
				user.setEmailVerifiedAt(LocalDateTime.now().minusDays(1));
				EmailToken token = createDeleteToken(tokenHash, userId, email);
				DeleteAccountDto dto = new DeleteAccountDto(code);
				
				when(emailTokenService.findValidEmailToken(code, purposeDelete)).thenReturn(token);
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(accountBaseService.setAccountDeleteTime(eq(userId), eq("felix"), any(LocalDateTime.class))).thenReturn(true);
				when(emailTokenBaseService.updateHashUsedAt(tokenHash)).thenReturn(true);
				
				BaseVo<Void> result = accountService.deleteAccount(userId, response, dto);
				
				assertThat(result.getIsSuccess()).isTrue();
				
				InOrder inOrder = inOrder(accountBaseService, emailTokenBaseService, myRedisTemplate, authService);
				inOrder.verify(accountBaseService).setAccountDeleteTime(eq(userId), eq("felix"), any(LocalDateTime.class));
				inOrder.verify(emailTokenBaseService).updateHashUsedAt(tokenHash);
				inOrder.verify(myRedisTemplate).deleteAll(CacheKeys.allUserKeys(userId));
				inOrder.verify(authService).invalidateSession(userId, response);
		}
		
		@Test
		void deleteAccount_shouldThrow_whenCodeInvalid() {
				String userId = "uuid-123";
				DeleteAccountDto dto = new DeleteAccountDto("bad-code");
				
				when(emailTokenService.findValidEmailToken("bad-code", purposeDelete))
								.thenThrow(new BusinessException(ErrorMap.INVALID_TOKEN));
				
				assertThatThrownBy(() -> accountService.deleteAccount(userId, response, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("INVALID_TOKEN");
				
				verify(accountBaseService, never()).selectByPK(anyString());
				verify(accountBaseService, never()).setAccountDeleteTime(anyString(), anyString(), any());
		}
		
		@Test
		void deleteAccount_shouldThrow_whenUserNotFound() {
				String userId = "missing";
				String code = "Ab12Cd";
				EmailToken token = createDeleteToken("hash-delete", userId, "felix@example.com");
				DeleteAccountDto dto = new DeleteAccountDto(code);
				
				when(emailTokenService.findValidEmailToken(code, purposeDelete)).thenReturn(token);
				when(accountBaseService.selectByPK(userId)).thenReturn(null);
				
				assertThatThrownBy(() -> accountService.deleteAccount(userId, response, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("USER_NOT_FOUND");
				
				verify(accountBaseService, never()).setAccountDeleteTime(anyString(), anyString(), any());
				verify(emailTokenBaseService, never()).updateHashUsedAt(anyString());
				verify(myRedisTemplate, never()).deleteAll(anyList());
				verify(authService, never()).invalidateSession(anyString(), any());
		}
		
		@Test
		void deleteAccount_shouldThrow_whenTokenBelongsToAnotherUser() {
				String userId = "uuid-123";
				String email = "felix@example.com";
				String code = "Ab12Cd";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(email);
				EmailToken token = createDeleteToken("hash-delete", "other-user", email);
				DeleteAccountDto dto = new DeleteAccountDto(code);
				
				when(emailTokenService.findValidEmailToken(code, purposeDelete)).thenReturn(token);
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				
				assertThatThrownBy(() -> accountService.deleteAccount(userId, response, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("INVALID_TOKEN");
				
				verify(accountBaseService, never()).setAccountDeleteTime(anyString(), anyString(), any());
				verify(emailTokenBaseService, never()).updateHashUsedAt(anyString());
		}
		
		@Test
		void deleteAccount_shouldThrow_whenEmailChangedAfterCodeIssued() {
				String userId = "uuid-123";
				String code = "Ab12Cd";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail("new@example.com");
				EmailToken token = createDeleteToken("hash-delete", userId, "old@example.com");
				DeleteAccountDto dto = new DeleteAccountDto(code);
				
				when(emailTokenService.findValidEmailToken(code, purposeDelete)).thenReturn(token);
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				
				assertThatThrownBy(() -> accountService.deleteAccount(userId, response, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("INVALID_TOKEN");
				
				verify(accountBaseService, never()).setAccountDeleteTime(anyString(), anyString(), any());
				verify(emailTokenBaseService, never()).updateHashUsedAt(anyString());
				verify(myRedisTemplate, never()).deleteAll(anyList());
				verify(authService, never()).invalidateSession(anyString(), any());
		}
		
		@Test
		void deleteAccount_shouldThrow_whenUserEmailNull() {
				String userId = "uuid-123";
				String code = "Ab12Cd";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(null);
				EmailToken token = createDeleteToken("hash-delete", userId, "felix@example.com");
				DeleteAccountDto dto = new DeleteAccountDto(code);
				
				when(emailTokenService.findValidEmailToken(code, purposeDelete)).thenReturn(token);
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				
				assertThatThrownBy(() -> accountService.deleteAccount(userId, response, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("INVALID_TOKEN");
				
				verify(accountBaseService, never()).setAccountDeleteTime(anyString(), anyString(), any());
		}
		
		@Test
		void deleteAccount_shouldThrow_whenSetDeleteTimeFails() {
				String userId = "uuid-123";
				String email = "felix@example.com";
				String code = "Ab12Cd";
				String tokenHash = "hash-delete";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(email);
				EmailToken token = createDeleteToken(tokenHash, userId, email);
				DeleteAccountDto dto = new DeleteAccountDto(code);
				
				when(emailTokenService.findValidEmailToken(code, purposeDelete)).thenReturn(token);
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(accountBaseService.setAccountDeleteTime(eq(userId), eq("felix"), any(LocalDateTime.class))).thenReturn(false);
				
				assertThatThrownBy(() -> accountService.deleteAccount(userId, response, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("DELETE_FAILED");
				
				verify(emailTokenBaseService, never()).updateHashUsedAt(anyString());
				verify(myRedisTemplate, never()).deleteAll(anyList());
				verify(authService, never()).invalidateSession(anyString(), any());
		}
		
		@Test
		void deleteAccount_shouldThrow_whenMarkUsedFails() {
				String userId = "uuid-123";
				String email = "felix@example.com";
				String code = "Ab12Cd";
				String tokenHash = "hash-delete";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(email);
				EmailToken token = createDeleteToken(tokenHash, userId, email);
				DeleteAccountDto dto = new DeleteAccountDto(code);
				
				when(emailTokenService.findValidEmailToken(code, purposeDelete)).thenReturn(token);
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(accountBaseService.setAccountDeleteTime(eq(userId), eq("felix"), any(LocalDateTime.class))).thenReturn(true);
				when(emailTokenBaseService.updateHashUsedAt(tokenHash)).thenReturn(false);
				
				assertThatThrownBy(() -> accountService.deleteAccount(userId, response, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("DELETE_FAILED");
				
				verify(myRedisTemplate, never()).deleteAll(anyList());
				verify(authService, never()).invalidateSession(anyString(), any());
		}
		
		// ============================================================
		// changePassword
		// ============================================================
		
		@Test
		void changePassword_shouldSuccess_andInvalidateSession() {
				String userId = "uuid-123";
				User user = createUser(userId, "felix", "encoded-old");
				ChangePasswordDto dto = new ChangePasswordDto("oldPass12", "newPass34");
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(passwordEncoder.matches("oldPass12", "encoded-old")).thenReturn(true);
				when(passwordEncoder.encode("newPass34")).thenReturn("encoded-new");
				when(accountBaseService.updatePasswordByPK(userId, "encoded-new")).thenReturn(true);
				
				BaseVo<Void> result = accountService.changePassword(userId, dto, response);
				
				assertThat(result.getIsSuccess()).isTrue();
				verify(accountBaseService).updatePasswordByPK(userId, "encoded-new");
				verify(authService).invalidateSession(userId, response);
		}
		
		@Test
		void changePassword_shouldThrow_whenUserNotFound() {
				String userId = "missing";
				ChangePasswordDto dto = new ChangePasswordDto("oldPass12", "newPass34");
				when(accountBaseService.selectByPK(userId)).thenReturn(null);
				
				assertThatThrownBy(() -> accountService.changePassword(userId, dto, response))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("USER_NOT_FOUND");
				
				verify(passwordEncoder, never()).matches(anyString(), anyString());
				verify(accountBaseService, never()).updatePasswordByPK(anyString(), anyString());
				verify(authService, never()).invalidateSession(anyString(), any());
		}
		
		@Test
		void changePassword_shouldThrow_whenOldPasswordMismatch() {
				String userId = "uuid-123";
				User user = createUser(userId, "felix", "encoded-old");
				ChangePasswordDto dto = new ChangePasswordDto("wrongPass1", "newPass34");
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(passwordEncoder.matches("wrongPass1", "encoded-old")).thenReturn(false);
				
				assertThatThrownBy(() -> accountService.changePassword(userId, dto, response))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("INVALID_CREDENTIALS");
				
				verify(accountBaseService, never()).updatePasswordByPK(anyString(), anyString());
				verify(authService, never()).invalidateSession(anyString(), any());
		}
		
		@Test
		void changePassword_shouldThrow_whenNewPasswordSameAsOld() {
				String userId = "uuid-123";
				User user = createUser(userId, "felix", "encoded-old");
				ChangePasswordDto dto = new ChangePasswordDto("samePass1", "samePass1");
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(passwordEncoder.matches("samePass1", "encoded-old")).thenReturn(true);
				
				assertThatThrownBy(() -> accountService.changePassword(userId, dto, response))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("PASSWORD_UNCHANGED");
				
				verify(passwordEncoder, never()).encode(anyString());
				verify(accountBaseService, never()).updatePasswordByPK(anyString(), anyString());
				verify(authService, never()).invalidateSession(anyString(), any());
		}
		
		@Test
		void changePassword_shouldThrow_whenUpdateFails() {
				String userId = "uuid-123";
				User user = createUser(userId, "felix", "encoded-old");
				ChangePasswordDto dto = new ChangePasswordDto("oldPass12", "newPass34");
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(passwordEncoder.matches("oldPass12", "encoded-old")).thenReturn(true);
				when(passwordEncoder.encode("newPass34")).thenReturn("encoded-new");
				when(accountBaseService.updatePasswordByPK(userId, "encoded-new")).thenReturn(false);
				
				assertThatThrownBy(() -> accountService.changePassword(userId, dto, response))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("UPDATE_FAILED");
				
				verify(authService, never()).invalidateSession(anyString(), any());
		}
		
		// ============================================================
		// updateEmail
		// ============================================================
		
		@Test
		void updateEmail_shouldThrow_whenUserNotFound() {
				String userId = "missing";
				EmailDto dto = new EmailDto("new@example.com");
				when(accountBaseService.selectByPK(userId)).thenReturn(null);
				
				assertThatThrownBy(() -> accountService.updateEmail(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("USER_NOT_FOUND");
				
				verify(accountBaseService, never()).countEmail(anyString());
				verify(accountBaseService, never()).updateEmailByPK(anyString(), anyString(), any());
				verify(emailTokenService, never()).sendVerifyTokenEmail(anyString(), anyString(), any());
		}
		
		@Test
		void updateEmail_shouldBindAndSend_whenFirstBind() {
				String userId = "uuid-123";
				String email = "new@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(null);
				user.setEmailVerifiedAt(null);
				EmailDto dto = new EmailDto(email);
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(accountBaseService.countEmail(email)).thenReturn(0L);
				when(accountBaseService.updateEmailByPK(userId, email, null)).thenReturn(true);
				when(localeMessageResolver.resolve("EMAIL_NEXT_PENDING")).thenReturn(PENDING_EN);
				
				BaseVo<EmailVo> result = accountService.updateEmail(userId, dto);
				
				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData().getEmail()).isEqualTo(email);
				assertThat(result.getData().getVerified()).isFalse();
				assertThat(result.getData().getNextStepMessage()).isEqualTo(PENDING_EN);
				verify(accountBaseService).updateEmailByPK(userId, email, null);
				verify(emailTokenService).sendVerifyTokenEmail(email, userId, purposeVerifyEmail);
		}
		
		@Test
		void updateEmail_shouldResend_whenSameUnverifiedEmail() {
				String userId = "uuid-123";
				String email = "pending@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(email);
				user.setEmailVerifiedAt(null);
				EmailDto dto = new EmailDto(email);
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(localeMessageResolver.resolve("EMAIL_NEXT_PENDING")).thenReturn(PENDING_EN);
				
				BaseVo<EmailVo> result = accountService.updateEmail(userId, dto);
				
				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData().getEmail()).isEqualTo(email);
				assertThat(result.getData().getVerified()).isFalse();
				assertThat(result.getData().getNextStepMessage()).isEqualTo(PENDING_EN);
				verify(accountBaseService, never()).countEmail(anyString());
				verify(accountBaseService, never()).updateEmailByPK(anyString(), anyString(), any());
				verify(emailTokenService).sendVerifyTokenEmail(email, userId, purposeVerifyEmail);
		}
		
		@Test
		void updateEmail_shouldThrow_whenSameEmailAlreadyVerified() {
				String userId = "uuid-123";
				String email = "verified@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(email);
				user.setEmailVerifiedAt(LocalDateTime.now());
				EmailDto dto = new EmailDto(email);
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				
				assertThatThrownBy(() -> accountService.updateEmail(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("EMAIL_ALREADY_VERIFIED");
				
				verify(accountBaseService, never()).countEmail(anyString());
				verify(accountBaseService, never()).updateEmailByPK(anyString(), anyString(), any());
				verify(emailTokenService, never()).sendVerifyTokenEmail(anyString(), anyString(), any());
		}
		
		@Test
		void updateEmail_shouldThrow_whenEmailTaken() {
				String userId = "uuid-123";
				String email = "taken@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(null);
				EmailDto dto = new EmailDto(email);
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(accountBaseService.countEmail(email)).thenReturn(1L);
				
				assertThatThrownBy(() -> accountService.updateEmail(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("EMAIL_TAKEN");
				
				verify(accountBaseService, never()).updateEmailByPK(anyString(), anyString(), any());
				verify(emailTokenService, never()).sendVerifyTokenEmail(anyString(), anyString(), any());
		}
		
		@Test
		void updateEmail_shouldThrow_whenUpdateFails() {
				String userId = "uuid-123";
				String email = "new@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(null);
				EmailDto dto = new EmailDto(email);
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(accountBaseService.countEmail(email)).thenReturn(0L);
				when(accountBaseService.updateEmailByPK(userId, email, null)).thenReturn(false);
				
				assertThatThrownBy(() -> accountService.updateEmail(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("UPDATE_FAILED");
				
				verify(emailTokenService, never()).sendVerifyTokenEmail(anyString(), anyString(), any());
		}
		
		@Test
		void updateEmail_shouldPropagate_whenSendVerifyTokenEmailFails() {
				String userId = "uuid-123";
				String email = "new@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(null);
				EmailDto dto = new EmailDto(email);
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(accountBaseService.countEmail(email)).thenReturn(0L);
				when(accountBaseService.updateEmailByPK(userId, email, null)).thenReturn(true);
				doThrow(new BusinessException(ErrorMap.EMAIL_CODE_FAILED))
								.when(emailTokenService).sendVerifyTokenEmail(email, userId, purposeVerifyEmail);
				
				assertThatThrownBy(() -> accountService.updateEmail(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("EMAIL_CODE_FAILED");
		}
		
		@Test
		void updateEmail_shouldChangeAndSend_whenDifferentUnverifiedEmail() {
				String userId = "uuid-123";
				String oldEmail = "old@example.com";
				String newEmail = "new@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(oldEmail);
				user.setEmailVerifiedAt(null);
				EmailDto dto = new EmailDto(newEmail);
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(accountBaseService.countEmail(newEmail)).thenReturn(0L);
				when(accountBaseService.updateEmailByPK(userId, newEmail, null)).thenReturn(true);
				when(localeMessageResolver.resolve("EMAIL_NEXT_PENDING")).thenReturn(PENDING_EN);
				
				BaseVo<EmailVo> result = accountService.updateEmail(userId, dto);
				
				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData().getEmail()).isEqualTo(newEmail);
				assertThat(result.getData().getVerified()).isFalse();
				assertThat(result.getData().getNextStepMessage()).isEqualTo(PENDING_EN);
				verify(accountBaseService).updateEmailByPK(userId, newEmail, null);
				verify(emailTokenService).sendVerifyTokenEmail(newEmail, userId, purposeVerifyEmail);
		}
		
		// ============================================================
		// queryEmailStatus
		// ============================================================
		
		@Test
		void queryEmailStatus_shouldThrow_whenUserNotFound() {
				String userId = "missing";
				when(accountBaseService.selectByPK(userId)).thenReturn(null);
				
				assertThatThrownBy(() -> accountService.queryEmailStatus(userId))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("USER_NOT_FOUND");
		}
		
		@Test
		void queryEmailStatus_shouldReturnBindHint_whenEmailNull() {
				String userId = "uuid-123";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(null);
				user.setEmailVerifiedAt(null);
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(localeMessageResolver.resolve("EMAIL_NEXT_BIND")).thenReturn(BIND_EN);
				
				BaseVo<EmailVo> result = accountService.queryEmailStatus(userId);
				
				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData().getEmail()).isNull();
				assertThat(result.getData().getVerified()).isFalse();
				assertThat(result.getData().getNextStepMessage()).isEqualTo(BIND_EN);
		}
		
		@Test
		void queryEmailStatus_shouldReturnVerifyHint_whenEmailPending() {
				String userId = "uuid-123";
				String email = "pending@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(email);
				user.setEmailVerifiedAt(null);
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(localeMessageResolver.resolve("EMAIL_NEXT_VERIFY")).thenReturn(VERIFY_EN);
				
				BaseVo<EmailVo> result = accountService.queryEmailStatus(userId);
				
				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData().getEmail()).isEqualTo(email);
				assertThat(result.getData().getVerified()).isFalse();
				assertThat(result.getData().getNextStepMessage()).isEqualTo(VERIFY_EN);
		}
		
		@Test
		void queryEmailStatus_shouldReturnVerified_whenEmailVerified() {
				String userId = "uuid-123";
				String email = "verified@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(email);
				user.setEmailVerifiedAt(LocalDateTime.now());
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(localeMessageResolver.resolve("EMAIL_NEXT_VERIFIED")).thenReturn(VERIFIED_EN);
				
				BaseVo<EmailVo> result = accountService.queryEmailStatus(userId);
				
				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData().getEmail()).isEqualTo(email);
				assertThat(result.getData().getVerified()).isTrue();
				assertThat(result.getData().getNextStepMessage()).isEqualTo(VERIFIED_EN);
		}
		
		@Test
		void queryEmailStatus_shouldReturnResolvedVerifiedHint_whenZhHk() {
				String userId = "uuid-123";
				String email = "verified@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(email);
				user.setEmailVerifiedAt(LocalDateTime.now());
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(localeMessageResolver.resolve("EMAIL_NEXT_VERIFIED")).thenReturn(VERIFIED_ZH_HK);
				
				BaseVo<EmailVo> result = accountService.queryEmailStatus(userId);
				
				assertThat(result.getData().getNextStepMessage()).isEqualTo(VERIFIED_ZH_HK);
		}
		
		@Test
		void queryEmailStatus_shouldReturnResolvedVerifiedHint_whenZhCn() {
				String userId = "uuid-123";
				String email = "verified@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(email);
				user.setEmailVerifiedAt(LocalDateTime.now());
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(localeMessageResolver.resolve("EMAIL_NEXT_VERIFIED")).thenReturn(VERIFIED_ZH_CN);
				
				BaseVo<EmailVo> result = accountService.queryEmailStatus(userId);
				
				assertThat(result.getData().getNextStepMessage()).isEqualTo(VERIFIED_ZH_CN);
		}
		
		@Test
		void updateEmail_shouldReturnResolvedPendingHint_whenZhHk() {
				String userId = "uuid-123";
				String email = "new@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(null);
				EmailDto dto = new EmailDto(email);
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(accountBaseService.countEmail(email)).thenReturn(0L);
				when(accountBaseService.updateEmailByPK(userId, email, null)).thenReturn(true);
				when(localeMessageResolver.resolve("EMAIL_NEXT_PENDING")).thenReturn(PENDING_ZH_HK);
				
				BaseVo<EmailVo> result = accountService.updateEmail(userId, dto);
				
				assertThat(result.getData().getNextStepMessage()).isEqualTo(PENDING_ZH_HK);
		}
		
		@Test
		void updateEmail_shouldReturnResolvedPendingHint_whenZhCn() {
				String userId = "uuid-123";
				String email = "new@example.com";
				User user = createUser(userId, "felix", "encoded");
				user.setEmail(null);
				EmailDto dto = new EmailDto(email);
				
				when(accountBaseService.selectByPK(userId)).thenReturn(user);
				when(accountBaseService.countEmail(email)).thenReturn(0L);
				when(accountBaseService.updateEmailByPK(userId, email, null)).thenReturn(true);
				when(localeMessageResolver.resolve("EMAIL_NEXT_PENDING")).thenReturn(PENDING_ZH_CN);
				
				BaseVo<EmailVo> result = accountService.updateEmail(userId, dto);
				
				assertThat(result.getData().getNextStepMessage()).isEqualTo(PENDING_ZH_CN);
		}
}
