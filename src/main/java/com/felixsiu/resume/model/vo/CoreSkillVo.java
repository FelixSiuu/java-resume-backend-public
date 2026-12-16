package com.felixsiu.resume.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CoreSkillVo {
		private Integer id;
		private String summary;
		private String summaryZhHk;
		private String summaryZhCn;
		private String details;
		private String detailsZhHk;
		private String detailsZhCn;
		private LocalDateTime createTime;
		private LocalDateTime updateTime;
}
