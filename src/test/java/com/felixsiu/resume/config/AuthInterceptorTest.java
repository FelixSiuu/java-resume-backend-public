package com.felixsiu.resume.config;

import com.felixsiu.resume.exception.ErrorResponseWriter;
import com.felixsiu.resume.model.ErrorMap;
import com.felixsiu.resume.utils.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthInterceptorTest {

		@Mock
		private JwtUtil jwtUtil;
		@Mock
		private CookieProperties cookieProperties;
		@Mock
		private ErrorResponseWriter errorResponseWriter;
		@Mock
		private HttpServletRequest request;
		@Mock
		private HttpServletResponse response;

		@InjectMocks
		private AuthInterceptor authInterceptor;

		@BeforeEach
		void setUp() {
				lenient().when(cookieProperties.getNameAccess()).thenReturn("access_token");
		}

		@Test
		void options_alwaysPasses_withoutJwtOrWriter() throws Exception {
				when(request.getMethod()).thenReturn("OPTIONS");

				assertThat(authInterceptor.preHandle(request, response, new Object())).isTrue();

				verifyNoInteractions(jwtUtil, errorResponseWriter);
		}

		@Test
		void missingCookie_writesUnauthorized() throws Exception {
				when(request.getMethod()).thenReturn("GET");
				when(request.getCookies()).thenReturn(null);

				assertThat(authInterceptor.preHandle(request, response, new Object())).isFalse();

				verify(errorResponseWriter).write(response, ErrorMap.UNAUTHORIZED);
				verifyNoInteractions(jwtUtil);
		}

		@Test
		void invalidToken_writesUnauthorized() throws Exception {
				when(request.getMethod()).thenReturn("GET");
				when(request.getCookies()).thenReturn(new Cookie[]{
								new Cookie("access_token", "bad-token")
				});
				when(jwtUtil.verifyToken("bad-token")).thenReturn(false);

				assertThat(authInterceptor.preHandle(request, response, new Object())).isFalse();

				verify(errorResponseWriter).write(response, ErrorMap.UNAUTHORIZED);
				verify(jwtUtil, never()).getUserIdFromToken(anyString());
		}

		@Test
		void validToken_setsUserIdAndPasses() throws Exception {
				when(request.getMethod()).thenReturn("GET");
				when(request.getCookies()).thenReturn(new Cookie[]{
								new Cookie("access_token", "jwt-xxx")
				});
				when(jwtUtil.verifyToken("jwt-xxx")).thenReturn(true);
				when(jwtUtil.getUserIdFromToken("jwt-xxx")).thenReturn("user-1");

				assertThat(authInterceptor.preHandle(request, response, new Object())).isTrue();

				verify(request).setAttribute("userId", "user-1");
				verifyNoInteractions(errorResponseWriter);
		}
}
