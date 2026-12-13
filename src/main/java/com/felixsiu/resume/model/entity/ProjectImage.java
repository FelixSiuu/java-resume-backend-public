package com.felixsiu.resume.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("project_images")
@Data
public class ProjectImage {
		@TableId(type = IdType.AUTO)
		private Integer id;
		private Integer projectId;
		private String imagePath;
		private String contentType;
		private Integer fileSize;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String caption;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String captionZhHk;
		@TableField(updateStrategy = FieldStrategy.ALWAYS)
		private String captionZhCn;
		private Boolean isHero;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private Integer onlyOneHero;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime createTime;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime updateTime;
}
