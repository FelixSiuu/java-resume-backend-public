package com.felixsiu.resume.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("about")
@Data
public class About {
		@TableId(type = IdType.AUTO)
		private Integer id;
		private String userId;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String paragraph;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String paragraphZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String paragraphZhCn;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime createTime;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime updateTime;
}
