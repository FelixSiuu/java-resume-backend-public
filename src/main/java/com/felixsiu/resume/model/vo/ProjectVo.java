package com.felixsiu.resume.model.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProjectVo {
		private String slug;
		private Integer sortOrder;
		private String name;
		private String nameZhHk;
		private String nameZhCn;
		private String value;
		private String valueZhHk;
		private String valueZhCn;
		private String summary;
		private String summaryZhHk;
		private String summaryZhCn;
		private List<String> stacks;
		private Boolean featured;
		private ProjectImageVo heroImage;
		private LocalDateTime createTime;
		private LocalDateTime updateTime;
}
