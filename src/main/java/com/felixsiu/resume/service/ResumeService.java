package com.felixsiu.resume.service;

import com.felixsiu.resume.model.vo.*;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class ResumeService {
		@Autowired
		private SpringTemplateEngine templateEngine;
		
		@Autowired
		private AboutService aboutService;
		
		@Autowired
		private CoreSkillsService coreSkillsService;
		
		@Autowired
		private EducationService educationService;
		
		@Autowired
		private WorkingExpService workingExpService;
		
		@Autowired
		private ContactService contactService;
		
		@Autowired
		private AvatarService avatarService;
		
		public String getResume(Model model, @RequestAttribute("userId") String userId) {
				// 1. 獲取所有數據
				List<AboutVo> aboutList = aboutService.getAboutMeForAdmin(userId).getData();
				List<CoreSkillVo> skillsList = coreSkillsService.getCoreSkillsForAdmin(userId).getData();
				List<EducationVo> eduList = educationService.getEducationForAdmin(userId).getData();
				List<WorkingExperienceVo> expList = workingExpService.getWorkingExperiencesForAdmin(userId).getData();
				ContactPublicVo contact = contactService.getContactForPublicApi(userId).getData();
				Map<String, String> socialLinks = contact.getSocialLinks();
				String avatarDataUrl = avatarService.getAvatarBase(userId);
				
				String displayName = contact.getDisplayName();
				String title = contact.getTitle();
				String email = contact.getEmail();
				String phone = contact.getPhone();
				String address = contact.getAddress();
				String linkedinUrl = socialLinks.get("linkedin");
				String githubUrl = socialLinks.get("github");
				
				// 2. 放入 Model (對應模板中的變數名稱)
				model.addAttribute("aboutList", aboutList);
				model.addAttribute("skillsList", skillsList);
				model.addAttribute("eduList", eduList);
				model.addAttribute("expList", expList);
				model.addAttribute("contact", contact);
				model.addAttribute("avatarDataUrl", avatarDataUrl);
				
				model.addAttribute("displayName", displayName);
				model.addAttribute("title", title);
				model.addAttribute("email", email);
				model.addAttribute("phone", phone);
				model.addAttribute("address", address);
				model.addAttribute("linkedinUrl", linkedinUrl);
				model.addAttribute("githubUrl", githubUrl);
				
				model.addAttribute("showDisplayName", displayName != null);
				model.addAttribute("showTitle", title != null);
				model.addAttribute("showEmail", email != null);
				model.addAttribute("showPhone", phone != null);
				model.addAttribute("showAddress", address != null);
				model.addAttribute("showLinkedin", linkedinUrl != null);
				model.addAttribute("showGithub", githubUrl != null);
				
				// 3. 返回模板名稱 (對應 resume-pdf.html)
				return "resume-pdf";
		}
		
		public ResponseEntity<InputStreamResource> exportPdf(String userId) throws IOException {
				// 1. 獲取所有數據
				List<AboutVo> aboutList = aboutService.getAboutMeForAdmin(userId).getData();
				List<CoreSkillVo> skillsList = coreSkillsService.getCoreSkillsForAdmin(userId).getData();
				List<EducationVo> eduList = educationService.getEducationForAdmin(userId).getData();
				List<WorkingExperienceVo> expList = workingExpService.getWorkingExperiencesForAdmin(userId).getData();
				ContactPublicVo contact = contactService.getContactForPublicApi(userId).getData();
				Map<String, String> socialLinks = contact.getSocialLinks();
				String avatarDataUrl = avatarService.getAvatarBase(userId);
				
				String displayName = contact.getDisplayName();
				String title = contact.getTitle();
				String email = contact.getEmail();
				String phone = contact.getPhone();
				String address = contact.getAddress();
				String linkedinUrl = socialLinks.get("linkedin");
				String githubUrl = socialLinks.get("github");
				
				// 2. 使用 Thymeleaf 渲染 HTML
				Context context = new Context();
				context.setVariable("aboutList", aboutList);
				context.setVariable("skillsList", skillsList);
				context.setVariable("eduList", eduList);
				context.setVariable("expList", expList);
				context.setVariable("contact", contact);
				context.setVariable("avatarDataUrl", avatarDataUrl);
				
				context.setVariable("displayName", displayName);
				context.setVariable("title", title);
				context.setVariable("email", email);
				context.setVariable("phone", phone);
				context.setVariable("address", address);
				context.setVariable("linkedinUrl", linkedinUrl);
				context.setVariable("githubUrl", githubUrl);
				
				context.setVariable("showDisplayName", displayName != null);
				context.setVariable("showTitle", title != null);
				context.setVariable("showEmail", email != null);
				context.setVariable("showPhone", phone != null);
				context.setVariable("showAddress", address != null);
				context.setVariable("showLinkedin", linkedinUrl != null);
				context.setVariable("showGithub", githubUrl != null);
				
				String html = templateEngine.process("resume-pdf", context);
				
				// 3. 轉換為 PDF
				ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
				PdfRendererBuilder builder = new PdfRendererBuilder();
				builder.useFastMode();
				builder.withHtmlContent(html, "http://localhost:8080");
				builder.toStream(outputStream);
				builder.run();
				
				// 4. 下載響應
				byte[] pdfBytes = outputStream.toByteArray();
				ByteArrayInputStream inputStream = new ByteArrayInputStream(pdfBytes);
				
				// 5. 構建下載響應
				HttpHeaders headers = new HttpHeaders();
				headers.add(
								HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Resume_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf"
				);
				
				return ResponseEntity.ok().headers(headers)
								.contentType(MediaType.APPLICATION_PDF)
								.body(new InputStreamResource(inputStream));
		}
}
