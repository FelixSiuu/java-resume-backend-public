package com.felixsiu.resume.model.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProjectDetailVo {
		private String slug;
		private String name;
		private String nameZhHk;
		private String nameZhCn;
		private String value;
		private String valueZhHk;
		private String valueZhCn;
		private String summary;
		private String summaryZhHk;
		private String summaryZhCn;
		private Boolean featured;
		private List<String> stacks;
		private String role;
		private String roleZhHk;
		private String roleZhCn;
		private String duration;
		private String durationZhHk;
		private String durationZhCn;
		private String challenge;
		private String challengeZhHk;
		private String challengeZhCn;
		private String solution;
		private String solutionZhHk;
		private String solutionZhCn;
		private String impact;
		private String impactZhHk;
		private String impactZhCn;
		private String liveUrl;
		private String repoUrl;
		private ProjectImageVo heroImage;
		private LocalDateTime createTime;
		private LocalDateTime updateTime;
}
