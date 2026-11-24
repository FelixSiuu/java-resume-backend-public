package com.felixsiu.resume.config;

import com.felixsiu.resume.exception.ErrorResponseWriter;
import com.felixsiu.resume.model.ErrorMap;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class XsrfInterceptorTest {

		@Mock
		private CookieProperties cookieProperties;
		@Mock
		private ErrorResponseWriter errorResponseWriter;
		@Mock
		private HttpServletRequest request;
		@Mock
		private HttpServletResponse response;

		@InjectMocks
		private XsrfInterceptor xsrfInterceptor;

		@BeforeEach
		void setUp() {
				lenient().when(cookieProperties.getNameXsrf()).thenReturn("XSRF-TOKEN");
		}

		@ParameterizedTest
		@ValueSource(strings = {"GET", "HEAD", "OPTIONS"})
		void safeMethods_alwaysPass(String method) throws Exception {
				when(request.getMethod()).thenReturn(method);

				assertThat(xsrfInterceptor.preHandle(request, response, new Object())).isTrue();

				verifyNoInteractions(errorResponseWriter);
		}

		@Test
		void post_missingHeader_writesInvalidXsrf() throws Exception {
				when(request.getMethod()).thenReturn("POST");
				when(request.getHeader("Xsrf-Token")).thenReturn(null);
				when(request.getCookies()).thenReturn(new Cookie[]{
								new Cookie("XSRF-TOKEN", "cookie-token")
				});

				assertThat(xsrfInterceptor.preHandle(request, response, new Object())).isFalse();

				verify(errorResponseWriter).write(response, ErrorMap.INVALID_XSRF);
		}

		@Test
		void post_missingCookie_writesInvalidXsrf() throws Exception {
				when(request.getMethod()).thenReturn("POST");
				when(request.getHeader("Xsrf-Token")).thenReturn("header-token");
				when(request.getCookies()).thenReturn(null);

				assertThat(xsrfInterceptor.preHandle(request, response, new Object())).isFalse();

				verify(errorResponseWriter).write(response, ErrorMap.INVALID_XSRF);
		}

		@Test
		void post_headerAndCookieMismatch_writesInvalidXsrf() throws Exception {
				when(request.getMethod()).thenReturn("POST");
				when(request.getHeader("Xsrf-Token")).thenReturn("header-token");
				when(request.getCookies()).thenReturn(new Cookie[]{
								new Cookie("XSRF-TOKEN", "cookie-token")
				});

				assertThat(xsrfInterceptor.preHandle(request, response, new Object())).isFalse();

				verify(errorResponseWriter).write(response, ErrorMap.INVALID_XSRF);
		}

		@Test
		void post_headerMatchesCookie_passes() throws Exception {
				when(request.getMethod()).thenReturn("POST");
				when(request.getHeader("Xsrf-Token")).thenReturn("same-token");
				when(request.getCookies()).thenReturn(new Cookie[]{
								new Cookie("XSRF-TOKEN", "same-token")
				});

				assertThat(xsrfInterceptor.preHandle(request, response, new Object())).isTrue();

				verifyNoInteractions(errorResponseWriter);
		}
}
