package com.felixsiu.resume.service.project;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.felixsiu.resume.model.entity.ProjectImage;
import com.felixsiu.resume.repository.ProjectImagesMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectImagesBaseService extends ServiceImpl<ProjectImagesMapper, ProjectImage> {
		
		/**
		 * query hero image
		 *
		 * @param projectId project id
		 * @return ProjectImage
		 */
		public ProjectImage getHeroImage(Integer projectId) {
				return this.getOne(new LambdaQueryWrapper<ProjectImage>()
								.eq(ProjectImage::getProjectId, projectId)
								.eq(ProjectImage::getIsHero, true)
								.eq(ProjectImage::getOnlyOneHero, projectId)
				);
		}
		
		/**
		 * query all hero images by user
		 *
		 * @param projectIds project id list
		 * @return List<ProjectImage>
		 */
		public List<ProjectImage> getHeroImages(List<Integer> projectIds) {
				return this.list(new LambdaQueryWrapper<ProjectImage>()
								.in(ProjectImage::getProjectId, projectIds)
								.eq(ProjectImage::getIsHero, true)
				);
		}
		
		public boolean insertHeroImage(ProjectImage entity) {
				return this.save(entity);
		}
		
		public boolean updateHeroImage(ProjectImage entity) {
				return this.updateById(entity);
		}
		
		public boolean updateHeroCaption(Integer heroImageId, String caption, String captionZhHk, String captionZhCn) {
				ProjectImage entity = new ProjectImage();
				entity.setId(heroImageId);
				entity.setCaption(caption);
				entity.setCaptionZhHk(captionZhHk);
				entity.setCaptionZhCn(captionZhCn);
				return this.updateById(entity);
		}
		
		public boolean deleteHeroImage(Integer projectId, String imagePath) {
				return this.remove(new LambdaQueryWrapper<ProjectImage>()
								.eq(ProjectImage::getProjectId, projectId)
								.eq(ProjectImage::getImagePath, imagePath)
								.eq(ProjectImage::getOnlyOneHero, projectId)
				);
		}
}
