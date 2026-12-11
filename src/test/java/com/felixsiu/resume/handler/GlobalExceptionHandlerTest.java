package com.felixsiu.resume.handler;

import com.felixsiu.resume.config.AuthInterceptor;
import com.felixsiu.resume.config.CorsProperties;
import com.felixsiu.resume.config.XsrfInterceptor;
import com.felixsiu.resume.controller.AuthController;
import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.i18n.ErrorMessageResolver;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MethodArgumentNotValidException 由 AuthControllerValidationTest 覆蓋，本檔不重複。
 * 多語文案由 ErrorMessageResolver 負責；此處 mock resolver，不斷言真實 properties。
 */
@WebMvcTest(controllers = AuthController.class)
class GlobalExceptionHandlerTest {

		private static final String VALID_REGISTER_BODY = """
						{"username":"felix","password":"Password1","email":"a@b.com"}
						""";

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
		void businessException_mapsToErrorMap() throws Exception {
				when(authService.register(any()))
								.thenThrow(new BusinessException(ErrorMap.USERNAME_TAKEN));
				when(errorMessageResolver.resolve(eq("USERNAME_TAKEN")))
								.thenReturn("User already exists");

				mockMvc.perform(post("/api/v1/auth/register")
												.contentType(MediaType.APPLICATION_JSON)
												.content(VALID_REGISTER_BODY))
								.andExpect(status().isConflict())
								.andExpect(jsonPath("$.isSuccess").value(false))
								.andExpect(jsonPath("$.code").value("USERNAME_TAKEN"))
								.andExpect(jsonPath("$.message").value("User already exists"));
		}

		@Test
		void duplicateKeyException_mapsToDuplicateKey() throws Exception {
				when(authService.register(any()))
								.thenThrow(new DuplicateKeyException("dup"));
				when(errorMessageResolver.resolve(eq("DUPLICATE_KEY")))
								.thenReturn("Operation failed: data already exists, please change and retry");

				mockMvc.perform(post("/api/v1/auth/register")
												.contentType(MediaType.APPLICATION_JSON)
												.content(VALID_REGISTER_BODY))
								.andExpect(status().isConflict())
								.andExpect(jsonPath("$.isSuccess").value(false))
								.andExpect(jsonPath("$.code").value("DUPLICATE_KEY"))
								.andExpect(jsonPath("$.message").value(
												"Operation failed: data already exists, please change and retry"));
		}

		@Test
		void unhandledException_mapsToInternalError() throws Exception {
				when(authService.register(any()))
								.thenThrow(new RuntimeException("boom"));
				when(errorMessageResolver.resolve(eq("INTERNAL_ERROR")))
								.thenReturn("Unknown system error, please contact admin");

				mockMvc.perform(post("/api/v1/auth/register")
												.contentType(MediaType.APPLICATION_JSON)
												.content(VALID_REGISTER_BODY))
								.andExpect(status().isInternalServerError())
								.andExpect(jsonPath("$.isSuccess").value(false))
								.andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
								.andExpect(jsonPath("$.message").value("Unknown system error, please contact admin"));
		}
}
