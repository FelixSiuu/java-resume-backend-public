package com.felixsiu.resume.utils;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EmailUtilTest {
		
		@Test
		void mask_shouldKeepFirstLocalCharAndDomain() {
				assertThat(EmailUtil.mask("felix@gmail.com")).isEqualTo("f****@gmail.com");
				assertThat(EmailUtil.mask("a@example.com")).isEqualTo("a****@example.com");
		}
}
