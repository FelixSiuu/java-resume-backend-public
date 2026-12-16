package com.felixsiu.resume.controller;

import com.felixsiu.resume.model.dto.ContactMessageDto;
import com.felixsiu.resume.model.vo.*;
import com.felixsiu.resume.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * 公開的個人資料接口
 */
@RestController
@RequestMapping("/api/v1/public")
@Tag(name = "Public Info", description = "公開的個人資料接口")
public class MyInfoPublicController {
		@Autowired
		EducationService educationService;
		@Autowired
		AboutService aboutService;
		@Autowired
		CoreSkillsService coreSkillsService;
		@Autowired
		WorkingExpService workingExpService;
		@Autowired
		ContactService contactService;
		@Autowired
		AuthService authService;
		@Autowired
		AvatarService avatarService;
		@Autowired
		ResumeService resumeService;
		@Autowired
		ProjectService projectService;
		@Autowired
		ContactMessageService contactMessageService;
		
		/**
		 * 關於我
		 */
		@GetMapping("/{username}/about")
		@Operation(summary = "透過用戶名獲取關於我")
		public BaseVo<List<AboutPublicVo>> about(
						@Parameter(description = "username 用戶名")
						@PathVariable String username
		) {
				String userId = authService.getUserId(username);
				return aboutService.getAboutMeForPublic(userId);
		}
		
		/**
		 * 核心技能
		 */
		@GetMapping("/{username}/coreSkills")
		@Operation(summary = "透過用戶名獲取核心技能")
		public BaseVo<List<CoreSkillPublicVo>> coreSkills(
						@Parameter(description = "username 用戶名")
						@PathVariable String username
		) {
				String userId = authService.getUserId(username);
				return coreSkillsService.getCoreSkillsForPublic(userId);
		}
		
		/**
		 * 工作經驗
		 */
		@GetMapping("/{username}/workingExperiences")
		@Operation(summary = "透過用戶名獲取工作經驗")
		public BaseVo<List<WorkingExperiencePublicVo>> workingExperiences(
						@Parameter(description = "username 用戶名")
						@PathVariable String username
		) {
				String userId = authService.getUserId(username);
				return workingExpService.getWorkingExperiencesForPublic(userId);
		}
		
		/**
		 * 教育程度
		 */
		@GetMapping("/{username}/education")
		@Operation(summary = "透過用戶名獲取教育程度")
		public BaseVo<List<EducationPublicVo>> education(
						@Parameter(description = "username 用戶名")
						@PathVariable String username
		) {
				String userId = authService.getUserId(username);
				return educationService.getEducationForPublic(userId);
		}
		
		/**
		 * 聯繫方式
		 */
		@GetMapping("/{username}/contact")
		@Operation(summary = "透過用戶名獲取聯繫方式")
		public BaseVo<ContactPublicVo> contact(
						@Parameter(description = "username 用戶名")
						@PathVariable String username
		) {
				String userId = authService.getUserId(username);
				return contactService.getContactForPublicApi(userId);
		}
		
		/**
		 * Avatar 頭像
		 */
		@GetMapping("/{username}/avatar")
		@Operation(summary = "透過用戶名獲取頭像")
		public BaseVo<AvatarVo> getAvatar(
						@Parameter(description = "username 用戶名")
						@PathVariable String username
		) {
				String userId = authService.getUserId(username);
				return avatarService.getAvatarUrl(userId);
		}
		
		/**
		 * 履歷預覽
		 */
		@GetMapping("/{username}/resume")
		@Operation(summary = "透過用戶名獲取履歷")
		public String resume(
						Model model,
						@Parameter(description = "username 用戶名")
						@PathVariable String username
		) {
				String userId = authService.getUserId(username);
				return resumeService.getResume(model, userId);
		}
		
		/**
		 * 履歷導出
		 */
		@GetMapping("/{username}/resume/export")
		@Operation(summary = "透過用戶名導出履歷")
		public ResponseEntity<InputStreamResource> exportPdf(
						@Parameter(description = "username 用戶名")
						@PathVariable String username
		) throws IOException {
				String userId = authService.getUserId(username);
				return resumeService.exportPdf(userId);
		}
		
		/**
		 * 項目列表
		 */
		@GetMapping("/{username}/projects")
		@Operation(summary = "透過用戶名獲取項目列表")
		public BaseVo<List<ProjectPublicVo>> projects(
						@Parameter(description = "username 用戶名")
						@PathVariable String username,
						@Parameter(description = "是否只顯示突出項目")
						@RequestParam(required = false, defaultValue = "false")
						Boolean featured
		) {
				String userId = authService.getUserId(username);
				return projectService.getProjectsForPublic(userId, featured);
		}
		
		/**
		 * 項目細節
		 */
		@GetMapping("/{username}/projects/{slug}")
		@Operation(summary = "透過用戶名與slug獲取項目細節")
		public BaseVo<ProjectDetailPublicVo> projectDetail(
						@Parameter(description = "username 用戶名")
						@PathVariable String username,
						@Parameter(description = "項目 slug")
						@PathVariable String slug
		) {
				String userId = authService.getUserId(username);
				return projectService.getProjectDetailForPublic(userId, slug);
		}
		
		@PostMapping("/{username}/messages")
		@Operation(summary = "公開站留言")
		public BaseVo<CoolDownVo> postMessage(
						@Parameter(description = "username 用戶名")
						@PathVariable String username,
						@RequestHeader("User-Agent") String userAgent,
						@Valid @RequestBody ContactMessageDto dto
		) {
				String userId = authService.getUserId(username);
				return contactMessageService.postMessage(userId, userAgent, dto);
		}
}
