package com.felixsiu.resume.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.felixsiu.resume.model.entity.ProjectImage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProjectImagesMapper extends BaseMapper<ProjectImage> {
}
