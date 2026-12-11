package com.felixsiu.resume.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("contact_message")
@Data
public class ContactMessage {
		@TableId(type = IdType.AUTO)
		private Integer id;
		private String userId;
		private String name;
		private String email;
		private String subject;
		private String message;
		private String status;
		private String notifyStatus;
		private String userAgent;
		@TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
		private LocalDateTime createTime;
}
