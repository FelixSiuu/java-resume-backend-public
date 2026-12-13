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
		private String summary;
		private String summaryZhHk;
		private String summaryZhCn;
		private String details;
		private String detailsZhHk;
		private String detailsZhCn;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime createTime;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime updateTime;
}