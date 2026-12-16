package com.felixsiu.resume.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AboutVo {
		private Integer id;
		private String paragraph;
		private String paragraphZhHk;
		private String paragraphZhCn;
		private LocalDateTime createTime;
		private LocalDateTime updateTime;
}
