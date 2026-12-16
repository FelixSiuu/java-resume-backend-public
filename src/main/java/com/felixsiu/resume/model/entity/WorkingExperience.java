package com.felixsiu.resume.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("working_experience")
@Data
public class WorkingExperience {
		@TableId(type = IdType.AUTO)
		private Integer id;
		private String userId;
		private String startDate;
		private String endDate;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String jobTitle;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String jobTitleZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String jobTitleZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String company;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String companyZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String companyZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String location;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String locationZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String locationZhCn;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime createTime;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime updateTime;
}
