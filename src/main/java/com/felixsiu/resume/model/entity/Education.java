package com.felixsiu.resume.model.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("education")
@Data
public class Education {
		@TableId(type = IdType.AUTO)
		private Integer id;
		private String userId;
		private String startDate;
		private String endDate;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String institution;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String institutionZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String institutionZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String degree;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String degreeZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String degreeZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String major;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String majorZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String majorZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String location;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String locationZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String locationZhCn;
}
