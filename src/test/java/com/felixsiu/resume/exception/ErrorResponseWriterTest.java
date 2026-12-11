package com.felixsiu.resume.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.felixsiu.resume.i18n.ErrorMessageResolver;
import com.felixsiu.resume.model.ErrorMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ErrorResponseWriterTest {

		@Mock
		private ErrorMessageResolver errorMessageResolver;

		private ErrorResponseWriter writer;

		@BeforeEach
		void setUp() {
				writer = new ErrorResponseWriter(errorMessageResolver, new ObjectMapper());
		}

		@Test
		void write_usesResolvedMessageFromResolver() throws Exception {
				when(errorMessageResolver.resolve(eq("UNAUTHORIZED")))
								.thenReturn("Session expired. Please log in again.");

				MockHttpServletResponse response = new MockHttpServletResponse();
				writer.write(response, ErrorMap.UNAUTHORIZED);

				assertThat(response.getStatus()).isEqualTo(401);
				assertThat(response.getContentAsString())
								.contains("\"code\":\"UNAUTHORIZED\"")
								.contains("\"message\":\"Session expired. Please log in again.\"")
								.contains("\"isSuccess\":false");
				verify(errorMessageResolver).resolve("UNAUTHORIZED");
		}
}
