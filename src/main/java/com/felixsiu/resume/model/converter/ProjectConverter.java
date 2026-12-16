package com.felixsiu.resume.model.converter;

import com.felixsiu.resume.i18n.SupportedLocale;
import com.felixsiu.resume.model.dto.ProjectDto;
import com.felixsiu.resume.model.dto.ProjectStackDto;
import com.felixsiu.resume.model.entity.Project;
import com.felixsiu.resume.model.entity.ProjectDetail;
import com.felixsiu.resume.model.entity.ProjectStack;
import com.felixsiu.resume.model.vo.*;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Component
public class ProjectConverter {
		/**
		 * convert stack entity to vo
		 *
		 * @param entityList stack entity
		 * @return stack vo
		 */
		public List<String> convertStackVo(List<ProjectStack> entityList) {
				return entityList.stream().map(ProjectStack::getStackName).collect(Collectors.toList());
		}
		
		/**
		 * convert stack dto to entity
		 *
		 * @param dtoList   stack dto
		 * @param projectId new project id
		 * @return stack entity list
		 */
		public List<ProjectStack> convertStackEntity(List<ProjectStackDto> dtoList, Integer projectId) {
				List<ProjectStack> projectStacks = new ArrayList<>();
				for (int i = 0; i < dtoList.size(); i++) {
						ProjectStack stackEntity = new ProjectStack();
						stackEntity.setProjectId(projectId);
						stackEntity.setSortOrder(i);
						stackEntity.setStackName(dtoList.get(i).stackName());
						projectStacks.add(stackEntity);
				}
				return projectStacks;
		}
		
		/**
		 * convert project entity to vo
		 *
		 * @param projectEntity      project entity
		 * @param projectStackVoList stack vo
		 * @return project vo
		 */
		public ProjectVo convertProjectVo(Project projectEntity, List<String> projectStackVoList, ProjectImageVo projectImageVo) {
				ProjectVo projectVo = new ProjectVo();
				projectVo.setSlug(projectEntity.getSlug());
				projectVo.setSortOrder(projectEntity.getSortOrder());
				projectVo.setName(projectEntity.getName());
				projectVo.setNameZhHk(projectEntity.getNameZhHk());
				projectVo.setNameZhCn(projectEntity.getNameZhCn());
				projectVo.setValue(projectEntity.getValue());
				projectVo.setValueZhHk(projectEntity.getValueZhHk());
				projectVo.setValueZhCn(projectEntity.getValueZhCn());
				projectVo.setSummary(projectEntity.getSummary());
				projectVo.setSummaryZhHk(projectEntity.getSummaryZhHk());
				projectVo.setSummaryZhCn(projectEntity.getSummaryZhCn());
				projectVo.setFeatured(projectEntity.getFeatured());
				projectVo.setStacks(projectStackVoList);
				projectVo.setHeroImage(projectImageVo);
				projectVo.setCreateTime(projectEntity.getCreateTime());
				projectVo.setUpdateTime(projectEntity.getUpdateTime());
				return projectVo;
		}
		
		/**
		 * convert project dto to entity
		 *
		 * @param userId    user id
		 * @param dto       project dto
		 * @param sortOrder sort order
		 * @return project entity
		 */
		public Project convertProjectEntity(String userId, ProjectDto dto, Integer sortOrder) {
				Project projectEntity = new Project();
				projectEntity.setUserId(userId);
				projectEntity.setSlug(dto.slug());
				projectEntity.setSortOrder(sortOrder);
				projectEntity.setName(dto.name());
				projectEntity.setNameZhHk(dto.nameZhHk());
				projectEntity.setNameZhCn(dto.nameZhCn());
				projectEntity.setValue(dto.value());
				projectEntity.setValueZhHk(dto.valueZhHk());
				projectEntity.setValueZhCn(dto.valueZhCn());
				projectEntity.setSummary(dto.summary());
				projectEntity.setSummaryZhHk(dto.summaryZhHk());
				projectEntity.setSummaryZhCn(dto.summaryZhCn());
				projectEntity.setFeatured(dto.featured());
				return projectEntity;
		}
		
		/**
		 * convert detail dto to entity
		 *
		 * @param dto       project dto
		 * @param projectId project id
		 * @return detail entity
		 */
		public ProjectDetail convertDetailEntity(ProjectDto dto, Integer projectId) {
				ProjectDetail projectDetailEntity = new ProjectDetail();
				projectDetailEntity.setProjectId(projectId);
				projectDetailEntity.setRole(dto.role());
				projectDetailEntity.setRoleZhHk(dto.roleZhHk());
				projectDetailEntity.setRoleZhCn(dto.roleZhCn());
				projectDetailEntity.setDuration(dto.duration());
				projectDetailEntity.setDurationZhHk(dto.durationZhHk());
				projectDetailEntity.setDurationZhCn(dto.durationZhCn());
				projectDetailEntity.setChallenge(dto.challenge());
				projectDetailEntity.setChallengeZhHk(dto.challengeZhHk());
				projectDetailEntity.setChallengeZhCn(dto.challengeZhCn());
				projectDetailEntity.setSolution(dto.solution());
				projectDetailEntity.setSolutionZhHk(dto.solutionZhHk());
				projectDetailEntity.setSolutionZhCn(dto.solutionZhCn());
				projectDetailEntity.setImpact(dto.impact());
				projectDetailEntity.setImpactZhHk(dto.impactZhHk());
				projectDetailEntity.setImpactZhCn(dto.impactZhCn());
				projectDetailEntity.setLiveUrl(dto.liveUrl());
				projectDetailEntity.setRepoUrl(dto.repoUrl());
				return projectDetailEntity;
		}
		
		/**
		 * convert project detail entity to vo
		 *
		 * @param projectEntity       project entity
		 * @param projectDetailEntity project detail entity
		 * @param projectStackVoList  stack vo
		 * @return detail vo
		 */
		public ProjectDetailVo convertProjectDetailVo(Project projectEntity, ProjectDetail projectDetailEntity, List<String> projectStackVoList, ProjectImageVo projectImageVo) {
				ProjectDetailVo projectDetailVo = new ProjectDetailVo();
				projectDetailVo.setSlug(projectEntity.getSlug());
				projectDetailVo.setName(projectEntity.getName());
				projectDetailVo.setNameZhHk(projectEntity.getNameZhHk());
				projectDetailVo.setNameZhCn(projectEntity.getNameZhCn());
				projectDetailVo.setValue(projectEntity.getValue());
				projectDetailVo.setValueZhHk(projectEntity.getValueZhHk());
				projectDetailVo.setValueZhCn(projectEntity.getValueZhCn());
				projectDetailVo.setSummary(projectEntity.getSummary());
				projectDetailVo.setSummaryZhHk(projectEntity.getSummaryZhHk());
				projectDetailVo.setSummaryZhCn(projectEntity.getSummaryZhCn());
				projectDetailVo.setFeatured(projectEntity.getFeatured());
				projectDetailVo.setStacks(projectStackVoList);
				projectDetailVo.setRole(projectDetailEntity.getRole());
				projectDetailVo.setRoleZhHk(projectDetailEntity.getRoleZhHk());
				projectDetailVo.setRoleZhCn(projectDetailEntity.getRoleZhCn());
				projectDetailVo.setDuration(projectDetailEntity.getDuration());
				projectDetailVo.setDurationZhHk(projectDetailEntity.getDurationZhHk());
				projectDetailVo.setDurationZhCn(projectDetailEntity.getDurationZhCn());
				projectDetailVo.setChallenge(projectDetailEntity.getChallenge());
				projectDetailVo.setChallengeZhHk(projectDetailEntity.getChallengeZhHk());
				projectDetailVo.setChallengeZhCn(projectDetailEntity.getChallengeZhCn());
				projectDetailVo.setSolution(projectDetailEntity.getSolution());
				projectDetailVo.setSolutionZhHk(projectDetailEntity.getSolutionZhHk());
				projectDetailVo.setSolutionZhCn(projectDetailEntity.getSolutionZhCn());
				projectDetailVo.setImpact(projectDetailEntity.getImpact());
				projectDetailVo.setImpactZhHk(projectDetailEntity.getImpactZhHk());
				projectDetailVo.setImpactZhCn(projectDetailEntity.getImpactZhCn());
				projectDetailVo.setLiveUrl(projectDetailEntity.getLiveUrl());
				projectDetailVo.setRepoUrl(projectDetailEntity.getRepoUrl());
				projectDetailVo.setHeroImage(projectImageVo);
				projectDetailVo.setCreateTime(projectDetailEntity.getCreateTime());
				projectDetailVo.setUpdateTime(projectDetailEntity.getUpdateTime());
				return projectDetailVo;
		}
		
		/**
		 * convert project image to public vo
		 *
		 * @param vo original project image vo
		 * @return ProjectImagePublicVo
		 */
		public ProjectImagePublicVo convertProjectImagePublicVo(ProjectImageVo vo) {
				Locale requestLocale = LocaleContextHolder.getLocale();
				
				ProjectImagePublicVo publicVo = new ProjectImagePublicVo();
				
				publicVo.setUrl(vo.getUrl());
				
				String captionZhHk = vo.getCaptionZhHk();
				String captionZhCn = vo.getCaptionZhCn();
				String caption = vo.getCaption();
				
				if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(captionZhHk)) {
						publicVo.setCaption(captionZhHk);
				} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(captionZhCn)) {
						publicVo.setCaption(captionZhCn);
				} else {
						publicVo.setCaption(caption);
				}
				
				return publicVo;
		}
		
		/**
		 * convert project list vo to public vo
		 *
		 * @param voList original vo list
		 * @return List<ProjectPublicVo>
		 */
		public List<ProjectPublicVo> convertProjectListPublicVo(List<ProjectVo> voList) {
				Locale requestLocale = LocaleContextHolder.getLocale();
				
				return voList.stream().map(vo -> {
						String name;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getNameZhHk())) {
								name = vo.getNameZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getNameZhCn())) {
								name = vo.getNameZhCn();
						} else {
								name = vo.getName();
						}
						
						String value;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getValueZhHk())) {
								value = vo.getValueZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getValueZhCn())) {
								value = vo.getValueZhCn();
						} else {
								value = vo.getValue();
						}
						
						String summary;
						if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getSummaryZhHk())) {
								summary = vo.getSummaryZhHk();
						} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getSummaryZhCn())) {
								summary = vo.getSummaryZhCn();
						} else {
								summary = vo.getSummary();
						}
						
						ProjectImagePublicVo projectImagePublicVo;
						if (vo.getHeroImage() != null) {
								projectImagePublicVo = convertProjectImagePublicVo(vo.getHeroImage());
						} else {
								projectImagePublicVo = null;
						}
						
						ProjectPublicVo publicVo = new ProjectPublicVo();
						publicVo.setSlug(vo.getSlug());
						publicVo.setSortOrder(vo.getSortOrder());
						publicVo.setStacks(vo.getStacks());
						publicVo.setFeatured(vo.getFeatured());
						publicVo.setCreateTime(vo.getCreateTime());
						publicVo.setUpdateTime(vo.getUpdateTime());
						publicVo.setName(name);
						publicVo.setValue(value);
						publicVo.setSummary(summary);
						publicVo.setHeroImage(projectImagePublicVo);
						
						return publicVo;
				}).toList();
		}
		
		public ProjectDetailPublicVo convertProjectDetailPublicVo(ProjectDetailVo vo) {
				Locale requestLocale = LocaleContextHolder.getLocale();
				ProjectDetailPublicVo publicVo = new ProjectDetailPublicVo();
				
				String name;
				if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getNameZhHk())) {
						name = vo.getNameZhHk();
				} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getNameZhCn())) {
						name = vo.getNameZhCn();
				} else {
						name = vo.getName();
				}
				
				String value;
				if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getValueZhHk())) {
						value = vo.getValueZhHk();
				} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getValueZhCn())) {
						value = vo.getValueZhCn();
				} else {
						value = vo.getValue();
				}
				
				String summary;
				if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getSummaryZhHk())) {
						summary = vo.getSummaryZhHk();
				} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getSummaryZhCn())) {
						summary = vo.getSummaryZhCn();
				} else {
						summary = vo.getSummary();
				}
				
				String role;
				if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getRoleZhHk())) {
						role = vo.getRoleZhHk();
				} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getRoleZhCn())) {
						role = vo.getRoleZhCn();
				} else {
						role = vo.getRole();
				}
				
				String duration;
				if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getDurationZhHk())) {
						duration = vo.getDurationZhHk();
				} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getDurationZhCn())) {
						duration = vo.getDurationZhCn();
				} else {
						duration = vo.getDuration();
				}
				
				String challenge;
				if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getChallengeZhHk())) {
						challenge = vo.getChallengeZhHk();
				} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getChallengeZhCn())) {
						challenge = vo.getChallengeZhCn();
				} else {
						challenge = vo.getChallenge();
				}
				
				String solution;
				if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getSolutionZhHk())) {
						solution = vo.getSolutionZhHk();
				} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getSolutionZhCn())) {
						solution = vo.getSolutionZhCn();
				} else {
						solution = vo.getSolution();
				}
				
				String impact;
				if (SupportedLocale.ZH_HK.equals(requestLocale) && StringUtils.hasText(vo.getImpactZhHk())) {
						impact = vo.getImpactZhHk();
				} else if (SupportedLocale.ZH_CN.equals(requestLocale) && StringUtils.hasText(vo.getImpactZhCn())) {
						impact = vo.getImpactZhCn();
				} else {
						impact = vo.getImpact();
				}
				
				ProjectImagePublicVo projectImagePublicVo;
				if (vo.getHeroImage() != null) {
						projectImagePublicVo = convertProjectImagePublicVo(vo.getHeroImage());
				} else {
						projectImagePublicVo = null;
				}
				
				publicVo.setSlug(vo.getSlug());
				publicVo.setStacks(vo.getStacks());
				publicVo.setFeatured(vo.getFeatured());
				publicVo.setCreateTime(vo.getCreateTime());
				publicVo.setUpdateTime(vo.getUpdateTime());
				publicVo.setLiveUrl(vo.getLiveUrl());
				publicVo.setRepoUrl(vo.getRepoUrl());
				publicVo.setCreateTime(vo.getCreateTime());
				publicVo.setUpdateTime(vo.getUpdateTime());
				publicVo.setName(name);
				publicVo.setValue(value);
				publicVo.setSummary(summary);
				publicVo.setRole(role);
				publicVo.setDuration(duration);
				publicVo.setChallenge(challenge);
				publicVo.setSolution(solution);
				publicVo.setImpact(impact);
				publicVo.setHeroImage(projectImagePublicVo);
				
				return publicVo;
		}
}
