package com.felixsiu.resume.model;

import lombok.Getter;

public enum EmailNotifyStatusMap {
		PENDING("PENDING", "waiting to send email"),
		SENT("SENT", "sent email"),
		FAILED("FAILED", "failed to send email"),;
		
		@Getter
		private final String name;
		@Getter
		private final String description;
		
		EmailNotifyStatusMap(String name, String description) {
				this.name = name;
				this.description = description;
		}
}
