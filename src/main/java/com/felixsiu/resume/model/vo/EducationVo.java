package com.felixsiu.resume.model.vo;

import lombok.Data;

@Data
public class EducationVo {
		private Integer id;
		private String startDate;
		private String endDate;
		private String institution;
		private String institutionZhHk;
		private String institutionZhCn;
		private String degree;
		private String degreeZhHk;
		private String degreeZhCn;
		private String major;
		private String majorZhHk;
		private String majorZhCn;
		private String location;
		private String locationZhHk;
		private String locationZhCn;
}
