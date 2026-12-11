package com.felixsiu.resume.controller;

import com.felixsiu.resume.config.AuthInterceptor;
import com.felixsiu.resume.config.CorsProperties;
import com.felixsiu.resume.config.LocaleConfig;
import com.felixsiu.resume.config.XsrfInterceptor;
import com.felixsiu.resume.i18n.ErrorMessageResolver;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 按註解種類煙測 {@code @Valid} → {@code MethodArgumentNotValidException} → GlobalExceptionHandler 管道。
 * 同種類註解在其他 DTO 不再重複走 MockMvc。
 * <p>
 * Validation 文案來自 {@code ValidationMessages*}，依 {@code ?lang=} 解析（需 {@link LocaleConfig}）。
 */
@WebMvcTest(controllers = AuthController.class)
@Import(LocaleConfig.class)
class AuthControllerValidationTest {
		
		@Autowired
		private MockMvc mockMvc;
		
		@MockitoBean
		private AuthService authService;
		@MockitoBean
		private AuthInterceptor authInterceptor;
		@MockitoBean
		private XsrfInterceptor xsrfInterceptor;
		@MockitoBean
		private CorsProperties corsProperties;
		@MockitoBean
		private ErrorMessageResolver errorMessageResolver;
		
		@BeforeEach
		void setUp() throws Exception {
				when(corsProperties.getAllowedOrigins()).thenReturn(List.of("http://localhost:3000"));
				when(authInterceptor.preHandle(any(), any(), any())).thenReturn(true);
				when(xsrfInterceptor.preHandle(any(), any(), any())).thenReturn(true);
		}
		
		@Test
		void register_nullUsername_returnsNotBlankMessage() throws Exception {
				// 用 null 而非 ""：空字串會同時觸發 @NotBlank 與 @Pattern，handler 只回第一個 FieldError
				mockMvc.perform(post("/api/v1/auth/register")
												.param("lang", "zh-HK")
												.contentType(MediaType.APPLICATION_JSON)
												.content("""
																{"username":null,"password":"Password1","email":"a@b.com"}
																"""))
								.andExpect(status().isBadRequest())
								.andExpect(jsonPath("$.isSuccess").value(false))
								.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
								.andExpect(jsonPath("$.message").value("username 不能為空"));
				
				verifyNoInteractions(authService);
		}
		
		@Test
		void register_nullUsername_returnsEnglishMessage_whenLangEn() throws Exception {
				mockMvc.perform(post("/api/v1/auth/register")
												.param("lang", "en")
												.contentType(MediaType.APPLICATION_JSON)
												.content("""
																{"username":null,"password":"Password1","email":"a@b.com"}
																"""))
								.andExpect(status().isBadRequest())
								.andExpect(jsonPath("$.isSuccess").value(false))
								.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
								.andExpect(jsonPath("$.message").value("Username is required"));
				
				verifyNoInteractions(authService);
		}
		
		@Test
		void register_shortUsername_returnsSizeMessage() throws Exception {
				mockMvc.perform(post("/api/v1/auth/register")
												.param("lang", "zh-HK")
												.contentType(MediaType.APPLICATION_JSON)
												.content("""
																{"username":"ab","password":"Password1","email":"a@b.com"}
																"""))
								.andExpect(status().isBadRequest())
								.andExpect(jsonPath("$.isSuccess").value(false))
								.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
								.andExpect(jsonPath("$.message").value("username 長度必須在 3-20 個字元之間"));
				
				verifyNoInteractions(authService);
		}
		
		@Test
		void register_invalidUsernamePattern_returnsPatternMessage() throws Exception {
				mockMvc.perform(post("/api/v1/auth/register")
												.param("lang", "zh-HK")
												.contentType(MediaType.APPLICATION_JSON)
												.content("""
																{"username":"felix!","password":"Password1","email":"a@b.com"}
																"""))
								.andExpect(status().isBadRequest())
								.andExpect(jsonPath("$.isSuccess").value(false))
								.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
								.andExpect(jsonPath("$.message").value("username 只能包含英文字母、數字、底線或連字號"));
				
				verifyNoInteractions(authService);
		}
		
		@Test
		void register_invalidEmail_returnsEmailMessage() throws Exception {
				mockMvc.perform(post("/api/v1/auth/register")
												.param("lang", "zh-HK")
												.contentType(MediaType.APPLICATION_JSON)
												.content("""
																{"username":"felix","password":"Password1","email":"not-an-email"}
																"""))
								.andExpect(status().isBadRequest())
								.andExpect(jsonPath("$.isSuccess").value(false))
								.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
								.andExpect(jsonPath("$.message").value("請輸入有效的電子郵件格式"));
				
				verifyNoInteractions(authService);
		}
		
		@Test
		void register_validBody_callsService() throws Exception {
				when(authService.register(any())).thenReturn(BaseVo.success(null));
				
				mockMvc.perform(post("/api/v1/auth/register")
												.contentType(MediaType.APPLICATION_JSON)
												.content("""
																{"username":"felix","password":"Password1","email":"a@b.com"}
																"""))
								.andExpect(status().isOk())
								.andExpect(jsonPath("$.isSuccess").value(true))
								.andExpect(jsonPath("$.code").value("OK"));
				
				verify(authService).register(any());
		}
}
