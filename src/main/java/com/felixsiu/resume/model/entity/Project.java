package com.felixsiu.resume.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("projects")
@Data
public class Project {
		@TableId(type = IdType.AUTO)
		private Integer id;
		private String userId;
		private String slug;
		private Integer sortOrder;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String name;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String nameZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String nameZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String value;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String valueZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String valueZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String summary;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String summaryZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String summaryZhCn;
		private Boolean featured;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime createTime;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime updateTime;
}
