package com.felixsiu.resume.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("core_skills")
@Data
public class CoreSkills {
		@TableId(type = IdType.AUTO)
		private Integer id;
		private String userId;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String summary;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String summaryZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String summaryZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String details;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String detailsZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String detailsZhCn;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime createTime;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime updateTime;
}
