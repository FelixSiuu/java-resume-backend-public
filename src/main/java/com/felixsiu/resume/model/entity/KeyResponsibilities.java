package com.felixsiu.resume.model.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("key_responsibilities")
@Data
public class KeyResponsibilities {
		@TableId(type = IdType.AUTO)
		private Integer id;
		private String userId;
		private Integer workingId;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String responsibility;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String responsibilityZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String responsibilityZhCn;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String title;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String titleZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String titleZhCn;
}
