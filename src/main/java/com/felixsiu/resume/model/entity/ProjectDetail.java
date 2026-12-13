package com.felixsiu.resume.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("project_detail")
@Data
public class ProjectDetail {
		@TableId(value = "project_id", type = IdType.INPUT)
		private Integer projectId;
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
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime createTime;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime updateTime;
}
