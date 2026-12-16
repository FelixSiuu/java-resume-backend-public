package com.felixsiu.resume.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("project_detail")
@Data
public class ProjectDetail {
		@TableId(value = "project_id", type = IdType.INPUT)
		private Integer projectId;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String role;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String roleZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String roleZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String duration;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String durationZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String durationZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String challenge;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String challengeZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String challengeZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String solution;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String solutionZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String solutionZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String impact;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String impactZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String impactZhCn;
		private String liveUrl;
		private String repoUrl;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime createTime;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime updateTime;
}
