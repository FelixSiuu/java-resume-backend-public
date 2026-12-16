package com.felixsiu.resume.service;

import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.i18n.SupportedLocale;
import com.felixsiu.resume.model.converter.ProjectConverter;
import com.felixsiu.resume.model.dto.ProjectDto;
import com.felixsiu.resume.model.dto.ProjectSortDto;
import com.felixsiu.resume.model.dto.ProjectStackDto;
import com.felixsiu.resume.model.entity.Project;
import com.felixsiu.resume.model.entity.ProjectDetail;
import com.felixsiu.resume.model.entity.ProjectStack;
import com.felixsiu.resume.model.vo.BaseVo;
import com.felixsiu.resume.model.vo.ProjectDetailPublicVo;
import com.felixsiu.resume.model.vo.ProjectDetailVo;
import com.felixsiu.resume.model.vo.ProjectImageVo;
import com.felixsiu.resume.model.vo.ProjectPublicVo;
import com.felixsiu.resume.model.vo.ProjectVo;
import com.felixsiu.resume.service.project.ProjectBaseService;
import com.felixsiu.resume.service.project.ProjectDetailService;
import com.felixsiu.resume.service.project.ProjectStacksService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {
		
		@Mock
		private ProjectBaseService projectBaseService;
		@Mock
		private ProjectStacksService projectStacksService;
		@Mock
		private ProjectDetailService projectDetailService;
		@Mock
		private ProjectImagesService projectImagesService;
		
		ProjectConverter projectConverter = new ProjectConverter();
		
		ProjectService projectService;
		
		private final String userId = "test-user-123";
		
		@BeforeEach
		void setUp() {
				projectService = new ProjectService();
				ReflectionTestUtils.setField(projectService, "projectBaseService", projectBaseService);
				ReflectionTestUtils.setField(projectService, "projectDetailService", projectDetailService);
				ReflectionTestUtils.setField(projectService, "projectStacksService", projectStacksService);
				ReflectionTestUtils.setField(projectService, "projectImagesService", projectImagesService);
				ReflectionTestUtils.setField(projectService, "projectConverter", projectConverter);
		}
		
		@AfterEach
		void clearLocale() {
				LocaleContextHolder.resetLocaleContext();
		}
		
		private Project project(Integer id, String slug) {
				Project project = new Project();
				project.setId(id);
				project.setSlug(slug);
				return project;
		}
		
		private ProjectStack stack(Integer projectId, String stackName, Integer sortOrder) {
				ProjectStack projectStack = new ProjectStack();
				projectStack.setProjectId(projectId);
				projectStack.setStackName(stackName);
				projectStack.setSortOrder(sortOrder);
				return projectStack;
		}
		
		private Project localizedProject() {
				Project project = project(1, "slug-1");
				project.setSortOrder(10);
				project.setFeatured(true);
				project.setName("Resume");
				project.setNameZhHk("履歷");
				project.setNameZhCn("简历");
				project.setValue("Portfolio");
				project.setValueZhHk("作品集");
				project.setValueZhCn("作品集简");
				project.setSummary("Summary");
				project.setSummaryZhHk("摘要");
				project.setSummaryZhCn("摘要简");
				return project;
		}
		
		private ProjectDetail localizedDetail() {
				ProjectDetail detail = new ProjectDetail();
				detail.setProjectId(1);
				detail.setRole("Engineer");
				detail.setRoleZhHk("工程師");
				detail.setRoleZhCn("工程师");
				detail.setDuration("2024");
				detail.setDurationZhHk("二零二四");
				detail.setDurationZhCn("二零二四简");
				detail.setChallenge("Scale");
				detail.setChallengeZhHk("規模");
				detail.setChallengeZhCn("规模");
				detail.setSolution("Cache");
				detail.setSolutionZhHk("快取");
				detail.setSolutionZhCn("缓存");
				detail.setImpact("Faster");
				detail.setImpactZhHk("更快");
				detail.setImpactZhCn("更快简");
				detail.setLiveUrl("https://live.example");
				detail.setRepoUrl("https://repo.example");
				return detail;
		}
		
		private ProjectImageVo localizedHero() {
				ProjectImageVo hero = new ProjectImageVo();
				hero.setUrl("https://cdn.example/full.jpg");
				hero.setCaption("Cover");
				hero.setCaptionZhHk("封面");
				hero.setCaptionZhCn("封面简");
				return hero;
		}
		
		private void stubProjectList(Project project, ProjectImageVo hero) {
				when(projectBaseService.selectList(userId, false)).thenReturn(List.of(project));
				when(projectStacksService.selectListByProjectIds(List.of(project.getId())))
								.thenReturn(List.of(stack(project.getId(), "Java", 0)));
				Map<Integer, ProjectImageVo> heroes = hero == null ? Map.of() : Map.of(project.getId(), hero);
				when(projectImagesService.getHeroImages(List.of(project.getId()))).thenReturn(heroes);
		}
		
		private void stubProjectDetail(Project project, ProjectDetail detail, ProjectImageVo hero) {
				when(projectBaseService.selectOneBySlug(userId, project.getSlug())).thenReturn(project);
				when(projectDetailService.selectOne(project.getId())).thenReturn(detail);
				when(projectStacksService.selectListByProjectId(project.getId()))
								.thenReturn(List.of(stack(project.getId(), "Java", 0)));
				when(projectImagesService.getFullSizeHeroImage(project.getId())).thenReturn(hero);
		}
		
		private ProjectDto createDto(
						String slug,
						String name,
						String value,
						String summary,
						List<ProjectStackDto> stackDtoList
		) {
				return new ProjectDto(
								slug,
								name, null, null,
								value, null, null,
								summary, null, null,
								true,
								stackDtoList,
								"role1", null, null,
								null, null, null,
								null, null, null,
								null, null, null,
								null, null, null,
								null, null
				);
		}
		
		@Test
		void getProjectsForAdmin_shouldReturnEmptyList_whenUserHasNoProjects() {
				when(projectBaseService.selectList(userId, false)).thenReturn(List.of());
				
				BaseVo<List<ProjectVo>> result = projectService.getProjectsForAdmin(userId, false);
				
				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData()).isEmpty();
				
				verify(projectBaseService).selectList(userId, false);
				verifyNoInteractions(projectStacksService, projectImagesService);
		}
		
		@Test
		void getProjectsForAdmin_shouldGroupStacksByProject_whenProjectsExist() {
				Project p1 = project(1, "slug-1");
				Project p2 = project(2, "slug-2");
				ProjectStack s1 = stack(1, "java", 0);
				ProjectStack s2 = stack(1, "spring", 1);
				ProjectStack s3 = stack(2, "mysql", 0);
				ProjectImageVo hero1 = new ProjectImageVo();
				hero1.setUrl("https://cdn.example/1.jpg?x-oss-process=image/resize,w_328");
				
				when(projectBaseService.selectList(userId, false)).thenReturn(List.of(p1, p2));
				when(projectStacksService.selectListByProjectIds(anyList())).thenReturn(List.of(s1, s2, s3));
				when(projectImagesService.getHeroImages(List.of(1, 2))).thenReturn(Map.of(1, hero1));
				
				BaseVo<List<ProjectVo>> result = projectService.getProjectsForAdmin(userId, false);
				
				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData()).hasSize(2);
				assertThat(result.getData().get(0).getStacks()).hasSize(2);
				assertThat(result.getData().get(1).getStacks()).hasSize(1);
				assertThat(result.getData().get(0).getStacks()).containsExactly("java", "spring");
				assertThat(result.getData().get(1).getStacks()).containsExactly("mysql");
				assertThat(result.getData().get(0).getHeroImage()).isSameAs(hero1);
				assertThat(result.getData().get(1).getHeroImage()).isNull();
		}
		
		@Test
		void getProjectDetailForAdmin_shouldThrow_whenSlugInValid() {
				String invalidSlug = "  ";
				
				assertThatThrownBy(() -> projectService.getProjectDetailForAdmin(userId, invalidSlug))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("INVALID_SLUG");
				
				verifyNoInteractions(projectBaseService, projectDetailService, projectStacksService);
		}
		
		@Test
		void getProjectDetailForAdmin_shouldThrow_whenProjectNotFound() {
				String slug = "slug-1";
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(null);
				
				assertThatThrownBy(() -> projectService.getProjectDetailForAdmin(userId, slug))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("PROJECT_NOT_FOUND");
				
				verifyNoInteractions(projectDetailService, projectStacksService);
		}
		
		@Test
		void getProjectDetailForAdmin_shouldThrow_whenDetailNotFound() {
				String slug = "slug-1";
				
				Project p1 = project(1, "slug-1");
				
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(p1);
				
				when(projectDetailService.selectOne(p1.getId())).thenReturn(null);
				
				assertThatThrownBy(() -> projectService.getProjectDetailForAdmin(userId, slug))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("PROJECT_DETAIL_NOT_FOUND");
				
				verify(projectStacksService, never()).selectListByProjectId(anyInt());
		}
		
		@Test
		void getProjectDetailForAdmin_shouldReturnSuccess_whenProjectFound() {
				String slug = "slug-1";
				
				Project p1 = project(1, "slug-1");
				p1.setName("Resume");
				p1.setNameZhHk("履歷");
				p1.setNameZhCn("简历");
				ProjectStack s1 = stack(1, "Next.js", 0);
				ProjectDetail d1 = new ProjectDetail();
				d1.setRole("role1");
				d1.setRoleZhHk("角色");
				d1.setRoleZhCn("角色简");
				ProjectImageVo hero = new ProjectImageVo();
				hero.setUrl("https://cdn.example/full.jpg");
				hero.setCaption("caption");
				hero.setCaptionZhHk("說明");
				hero.setCaptionZhCn("说明");
				
				when(projectBaseService.selectOneBySlug(userId, slug)).thenReturn(p1);
				when(projectStacksService.selectListByProjectId(1)).thenReturn(List.of(s1));
				when(projectDetailService.selectOne(1)).thenReturn(d1);
				when(projectImagesService.getFullSizeHeroImage(1)).thenReturn(hero);
				
				BaseVo<ProjectDetailVo> result = projectService.getProjectDetailForAdmin(userId, slug);
				
				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData().getSlug()).isEqualTo("slug-1");
				assertThat(result.getData().getStacks()).containsExactly("Next.js");
				assertThat(result.getData().getRole()).isEqualTo("role1");
				assertThat(result.getData().getName()).isEqualTo("Resume");
				assertThat(result.getData().getNameZhHk()).isEqualTo("履歷");
				assertThat(result.getData().getNameZhCn()).isEqualTo("简历");
				assertThat(result.getData().getRoleZhHk()).isEqualTo("角色");
				assertThat(result.getData().getRoleZhCn()).isEqualTo("角色简");
				assertThat(result.getData().getHeroImage()).isSameAs(hero);
				assertThat(result.getData().getHeroImage().getCaptionZhHk()).isEqualTo("說明");
		}
		
		@Test
		void getProjectsForPublic_shouldReturnEmptyList_whenUserHasNoProjects() {
				when(projectBaseService.selectList(userId, false)).thenReturn(List.of());
				
				BaseVo<List<ProjectPublicVo>> result = projectService.getProjectsForPublic(userId, false);
				
				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData()).isEmpty();
				verifyNoInteractions(projectStacksService, projectImagesService);
		}
		
		@Test
		void getProjectsForPublic_shouldSelectZhHkFields_whenTranslationsExist() {
				LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
				Project project = localizedProject();
				stubProjectList(project, localizedHero());
				
				ProjectPublicVo vo = projectService.getProjectsForPublic(userId, false).getData().get(0);
				
				assertThat(vo.getSlug()).isEqualTo("slug-1");
				assertThat(vo.getStacks()).containsExactly("Java");
				assertThat(vo.getName()).isEqualTo("履歷");
				assertThat(vo.getValue()).isEqualTo("作品集");
				assertThat(vo.getSummary()).isEqualTo("摘要");
				assertThat(vo.getHeroImage().getUrl()).isEqualTo("https://cdn.example/full.jpg");
				assertThat(vo.getHeroImage().getCaption()).isEqualTo("封面");
		}
		
		@Test
		void getProjectsForPublic_shouldSelectZhCnFields_whenTranslationsExist() {
				LocaleContextHolder.setLocale(SupportedLocale.ZH_CN);
				stubProjectList(localizedProject(), localizedHero());
				
				ProjectPublicVo vo = projectService.getProjectsForPublic(userId, false).getData().get(0);
				
				assertThat(vo.getName()).isEqualTo("简历");
				assertThat(vo.getValue()).isEqualTo("作品集简");
				assertThat(vo.getSummary()).isEqualTo("摘要简");
				assertThat(vo.getHeroImage().getCaption()).isEqualTo("封面简");
		}
		
		@Test
		void getProjectsForPublic_shouldUseDefaultFields_whenLocaleIsEn() {
				LocaleContextHolder.setLocale(SupportedLocale.EN);
				stubProjectList(localizedProject(), localizedHero());
				
				ProjectPublicVo vo = projectService.getProjectsForPublic(userId, false).getData().get(0);
				
				assertThat(vo.getName()).isEqualTo("Resume");
				assertThat(vo.getValue()).isEqualTo("Portfolio");
				assertThat(vo.getSummary()).isEqualTo("Summary");
				assertThat(vo.getHeroImage().getCaption()).isEqualTo("Cover");
		}
		
		@Test
		void getProjectsForPublic_shouldFallbackPerField_whenSomeTranslationsMissing() {
				LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
				Project project = localizedProject();
				project.setNameZhHk("  ");
				project.setSummaryZhHk(null);
				ProjectImageVo hero = localizedHero();
				hero.setCaptionZhHk("");
				stubProjectList(project, hero);
				
				ProjectPublicVo vo = projectService.getProjectsForPublic(userId, false).getData().get(0);
				
				assertThat(vo.getName()).isEqualTo("Resume");
				assertThat(vo.getValue()).isEqualTo("作品集");
				assertThat(vo.getSummary()).isEqualTo("Summary");
				assertThat(vo.getHeroImage().getCaption()).isEqualTo("Cover");
		}
		
		@Test
		void getProjectsForPublic_shouldAllowNullHeroImage() {
				LocaleContextHolder.setLocale(SupportedLocale.EN);
				stubProjectList(localizedProject(), null);
				
				ProjectPublicVo vo = projectService.getProjectsForPublic(userId, false).getData().get(0);
				
				assertThat(vo.getName()).isEqualTo("Resume");
				assertThat(vo.getHeroImage()).isNull();
		}
		
		@Test
		void getProjectDetailForPublic_shouldThrow_whenSlugInValid() {
				assertThatThrownBy(() -> projectService.getProjectDetailForPublic(userId, "  "))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("INVALID_SLUG");
				
				verifyNoInteractions(projectBaseService, projectDetailService, projectStacksService);
		}
		
		@Test
		void getProjectDetailForPublic_shouldSelectZhHkFields_whenTranslationsExist() {
				LocaleContextHolder.setLocale(SupportedLocale.ZH_HK);
				Project project = localizedProject();
				stubProjectDetail(project, localizedDetail(), localizedHero());
				
				ProjectDetailPublicVo vo = projectService.getProjectDetailForPublic(userId, project.getSlug()).getData();
				
				assertThat(vo.getSlug()).isEqualTo("slug-1");
				assertThat(vo.getStacks()).containsExactly("Java");
				assertThat(vo.getName()).isEqualTo("履歷");
				assertThat(vo.getValue()).isEqualTo("作品集");
				assertThat(vo.getSummary()).isEqualTo("摘要");
				assertThat(vo.getRole()).isEqualTo("工程師");
				assertThat(vo.getDuration()).isEqualTo("二零二四");
				assertThat(vo.getChallenge()).isEqualTo("規模");
				assertThat(vo.getSolution()).isEqualTo("快取");
				assertThat(vo.getImpact()).isEqualTo("更快");
				assertThat(vo.getLiveUrl()).isEqualTo("https://live.example");
				assertThat(vo.getRepoUrl()).isEqualTo("https://repo.example");
				assertThat(vo.getHeroImage().getCaption()).isEqualTo("封面");
		}
		
		@Test
		void getProjectDetailForPublic_shouldUseDefaultFields_whenLocaleIsEn() {
				LocaleContextHolder.setLocale(SupportedLocale.EN);
				Project project = localizedProject();
				stubProjectDetail(project, localizedDetail(), localizedHero());
				
				ProjectDetailPublicVo vo = projectService.getProjectDetailForPublic(userId, project.getSlug()).getData();
				
				assertThat(vo.getName()).isEqualTo("Resume");
				assertThat(vo.getRole()).isEqualTo("Engineer");
				assertThat(vo.getDuration()).isEqualTo("2024");
				assertThat(vo.getChallenge()).isEqualTo("Scale");
				assertThat(vo.getSolution()).isEqualTo("Cache");
				assertThat(vo.getImpact()).isEqualTo("Faster");
				assertThat(vo.getHeroImage().getCaption()).isEqualTo("Cover");
		}
		
		@Test
		void getProjectDetailForPublic_shouldFallbackPerField_whenSomeTranslationsMissing() {
				LocaleContextHolder.setLocale(SupportedLocale.ZH_CN);
				Project project = localizedProject();
				project.setValueZhCn(null);
				ProjectDetail detail = localizedDetail();
				detail.setRoleZhCn("  ");
				detail.setImpactZhCn(null);
				ProjectImageVo hero = localizedHero();
				hero.setCaptionZhCn("");
				stubProjectDetail(project, detail, hero);
				
				ProjectDetailPublicVo vo = projectService.getProjectDetailForPublic(userId, project.getSlug()).getData();
				
				assertThat(vo.getName()).isEqualTo("简历");
				assertThat(vo.getValue()).isEqualTo("Portfolio");
				assertThat(vo.getRole()).isEqualTo("Engineer");
				assertThat(vo.getDuration()).isEqualTo("二零二四简");
				assertThat(vo.getImpact()).isEqualTo("Faster");
				assertThat(vo.getHeroImage().getCaption()).isEqualTo("Cover");
		}
		
		@Test
		void addProject_shouldSuccess_whenValidInput() {
				
				ProjectDto dto = createDto("slug-1", "name-1", "value-1", "summary-1", List.of(new ProjectStackDto("stack1")));
				
				when(projectBaseService.getLastSortOrder(userId)).thenReturn(50);
				when(projectBaseService.insert(any(Project.class))).thenAnswer(invocation -> {
						Project p = invocation.getArgument(0);
						p.setId(100);
						return true;
				});
				when(projectStacksService.insertBatch(anyList())).thenReturn(true);
				when(projectDetailService.insert(any(ProjectDetail.class))).thenReturn(true);
				
				BaseVo<Void> result = projectService.addProject(userId, dto);
				
				// 驗證sortOrder計算
				ArgumentCaptor<Project> projectCaptor = ArgumentCaptor.forClass(Project.class);
				verify(projectBaseService).insert(projectCaptor.capture());
				assertThat(projectCaptor.getValue().getSortOrder()).isEqualTo(60); // 50 + 10
				
				// 驗證stack拿到回填的id
				ArgumentCaptor<List<ProjectStack>> stackCaptor = ArgumentCaptor.forClass(List.class);
				verify(projectStacksService).insertBatch(stackCaptor.capture());
				assertThat(stackCaptor.getValue())
								.hasSize(1)
								.allMatch(s -> s.getProjectId() == 100);
				
				// 驗證detail拿到回填的id與role
				ArgumentCaptor<ProjectDetail> detailCaptor = ArgumentCaptor.forClass(ProjectDetail.class);
				verify(projectDetailService).insert(detailCaptor.capture());
				assertThat(detailCaptor.getValue().getProjectId()).isEqualTo(100);
				assertThat(detailCaptor.getValue().getRole()).isEqualTo("role1");
				
				assertThat(result.getIsSuccess()).isTrue();
		}
		
		@Test
		void addProject_shouldThrow_whenSlugIsEmpty() {
				ProjectDto dto = createDto(null, "name-1", "value-1", "summary-1", List.of(new ProjectStackDto("stack1")));
				
				assertThatThrownBy(() -> projectService.addProject(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("MISSING_PARAM");
				
				verifyNoInteractions(projectBaseService, projectStacksService, projectDetailService);
		}
		
		@Test
		void addProject_shouldThrow_whenNameIsMissing() {
				ProjectDto dto = createDto("slug-1", null, "value-1", "summary-1", List.of(new ProjectStackDto("stack1")));
				
				assertThatThrownBy(() -> projectService.addProject(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("MISSING_PARAM");
				
				verifyNoInteractions(projectBaseService, projectStacksService, projectDetailService);
		}
		
		@Test
		void addProject_shouldThrow_whenStackListIsEmpty() {
				
				ProjectDto dto = createDto("slug-1", "name-1", "value-1", "summary-1", List.of());
				
				assertThatThrownBy(() -> projectService.addProject(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("MISSING_PARAM");
				
				verifyNoInteractions(projectBaseService, projectStacksService, projectDetailService);
		}
		
		@Test
		void addProject_shouldThrow_whenSlugIsRepeated() {
				
				ProjectDto dto = createDto("repeated-slug", "name-1", "value-1", "summary-1", List.of(new ProjectStackDto("stack1")));
				
				when(projectBaseService.selectOneBySlug(userId, dto.slug())).thenReturn(project(1, dto.slug()));
				
				assertThatThrownBy(() -> projectService.addProject(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("SLUG_TAKEN");
				
				verifyNoMoreInteractions(projectBaseService);
				verifyNoInteractions(projectStacksService, projectDetailService);
		}
		
		@Test
		void addProject_shouldThrow_whenIdNotBackfilled() {
				
				ProjectDto dto = createDto("slug-1", "name-1", "value-1", "summary-1", List.of(new ProjectStackDto("stack1")));
				
				// 模擬資料庫插入成功，但沒有回填 ID (ID 依然是 null)
				when(projectBaseService.insert(any(Project.class))).thenAnswer(invocation -> {
						Project p = invocation.getArgument(0);
						// p.setId(100);
						return true;
				});
				
				assertThatThrownBy(() -> projectService.addProject(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("CREATE_FAILED");
				
				verify(projectStacksService, never()).insertBatch(anyList());
		}
		
		@Test
		void editProject_shouldThrow_whenProjectNotFound() {
				
				ProjectDto dto = createDto("slug-1", "name-1", "value-1", "summary-1", List.of(new ProjectStackDto("stack1")));
				
				when(projectBaseService.selectOneBySlug(userId, "slug-1")).thenReturn(null);
				
				assertThatThrownBy(() -> projectService.editProject(userId, "slug-1", dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("PROJECT_NOT_FOUND");
				
				verify(projectBaseService, never()).updateByPK(any());
				verifyNoInteractions(projectDetailService, projectStacksService);
				
		}
		
		@Test
		void editProject_shouldThrow_whenNewSlugIsRepeated() {
				ProjectDto dto = createDto("new-slug", "name-1", "value-1", "summary-1", List.of(new ProjectStackDto("stack1")));
				String newSlug = dto.slug();
				
				when(projectBaseService.selectOneBySlug(userId, "slug")).thenReturn(project(1, "slug"));
				when(projectBaseService.selectOneBySlug(userId, newSlug)).thenReturn(project(2, newSlug));
				
				assertThatThrownBy(() -> projectService.editProject(userId, "slug", dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("SLUG_TAKEN");
				
				verify(projectBaseService, never()).updateByPK(any());
				verifyNoInteractions(projectDetailService, projectStacksService);
				
		}
		
		@Test
		void editProject_shouldThrow_whenUpdateProjectFailed() {
				ProjectDto dto = createDto("slug-1", "name-1", "value-1", "summary-1", List.of(new ProjectStackDto("stack1")));
				
				when(projectBaseService.selectOneBySlug(userId, "slug-1")).thenReturn(project(1, "slug-1"));
				when(projectBaseService.updateByPK(any())).thenReturn(false);
				
				assertThatThrownBy(() -> projectService.editProject(userId, "slug-1", dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("PROJECT_UPDATE_FAILED");
				
				verifyNoInteractions(projectDetailService, projectStacksService);
		}
		
		@Test
		void editProject_shouldThrow_whenDetailNotFound() {
				ProjectDto dto = createDto("slug-1", "name-1", "value-1", "summary-1", List.of(new ProjectStackDto("stack1")));
				
				when(projectBaseService.selectOneBySlug(userId, "slug-1")).thenReturn(project(1, "slug-1"));
				when(projectBaseService.updateByPK(any())).thenReturn(true);
				
				when(projectDetailService.selectOne(anyInt())).thenReturn(null);
				
				assertThatThrownBy(() -> projectService.editProject(userId, "slug-1", dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("PROJECT_DETAIL_NOT_FOUND");
				
				verify(projectDetailService, never()).updateByPK(any());
				verifyNoInteractions(projectStacksService);
		}
		
		@Test
		void editProject_shouldThrow_whenDetailUpdateFailed() {
				ProjectDto dto = createDto("slug-1", "name-1", "value-1", "summary-1", List.of(new ProjectStackDto("stack1")));
				
				ProjectDetail projectDetail = new ProjectDetail();
				projectDetail.setProjectId(1);
				
				when(projectBaseService.selectOneBySlug(userId, "slug-1")).thenReturn(project(1, "slug-1"));
				when(projectBaseService.updateByPK(any())).thenReturn(true);
				
				when(projectDetailService.selectOne(anyInt())).thenReturn(projectDetail);
				when(projectDetailService.updateByPK(any())).thenReturn(false);
				
				assertThatThrownBy(() -> projectService.editProject(userId, "slug-1", dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("PROJECT_DETAIL_UPDATE_FAILED");
				
				verifyNoInteractions(projectStacksService);
		}
		
		@Test
		void editProject_shouldThrow_whenStackRemoveFailed() {
				ProjectDto dto = createDto("slug-1", "name-1", "value-1", "summary-1", List.of(new ProjectStackDto("stack1")));
				
				ProjectDetail projectDetail = new ProjectDetail();
				projectDetail.setProjectId(1);
				
				when(projectBaseService.selectOneBySlug(userId, "slug-1")).thenReturn(project(1, "slug-1"));
				when(projectBaseService.updateByPK(any())).thenReturn(true);
				
				when(projectDetailService.selectOne(anyInt())).thenReturn(projectDetail);
				when(projectDetailService.updateByPK(any())).thenReturn(true);
				
				when(projectStacksService.deleteByProjectId(anyInt())).thenReturn(false);
				
				assertThatThrownBy(() -> projectService.editProject(userId, "slug-1", dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("PROJECT_STACKS_UPDATE_FAILED");
				
				verify(projectStacksService, never()).insertBatch(anyList());
		}
		
		@Test
		void editProject_shouldSuccess_whenAllServicesPass() {
				ProjectDto dto = createDto("new-slug", "new-name", "new-value", "new-summary", List.of(new ProjectStackDto("stack1")));
				String newSlug = dto.slug();
				
				Project existing = new Project();
				existing.setId(100);
				existing.setSlug("slug-1");
				existing.setSortOrder(50);
				
				when(projectBaseService.selectOneBySlug(userId, "slug-1")).thenReturn(existing);
				when(projectBaseService.selectOneBySlug(userId, newSlug)).thenReturn(null);
				when(projectBaseService.updateByPK(any(Project.class))).thenReturn(true);
				
				ProjectDetail existingDetail = new ProjectDetail();
				existingDetail.setProjectId(100);
				when(projectDetailService.selectOne(100)).thenReturn(existingDetail);
				when(projectDetailService.updateByPK(any(ProjectDetail.class))).thenReturn(true);
				
				when(projectStacksService.deleteByProjectId(100)).thenReturn(true);
				when(projectStacksService.insertBatch(anyList())).thenReturn(true);
				
				BaseVo<Void> result = projectService.editProject(userId, "slug-1", dto);
				
				ArgumentCaptor<ProjectDetail> detailCaptor = ArgumentCaptor.forClass(ProjectDetail.class);
				verify(projectDetailService).updateByPK(detailCaptor.capture());
				assertThat(detailCaptor.getValue().getProjectId()).isEqualTo(100);
				
				assertThat(result.getIsSuccess()).isTrue();
		}
		
		@Test
		void deleteProject_shouldThrow_whenProjectNotFound() {
				when(projectBaseService.selectOneBySlug(userId, "slug-1")).thenReturn(null);
				
				assertThatThrownBy(() -> projectService.deleteProject(userId, "slug-1"))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("RESOURCE_NOT_FOUND");
				
				verify(projectBaseService, never()).deleteByPKAndUser(any(), any());
				verifyNoInteractions(projectImagesService);
		}
		
		@Test
		void deleteProject_shouldReturnSuccess_whenDeleteSucceedsWithoutHero() {
				when(projectBaseService.selectOneBySlug(userId, "slug-1")).thenReturn(project(100, "slug-1"));
				when(projectImagesService.getHeroImageKey(100)).thenReturn(null);
				when(projectBaseService.deleteByPKAndUser(userId, 100)).thenReturn(true);
				
				BaseVo<Void> result = projectService.deleteProject(userId, "slug-1");
				
				assertThat(result.getIsSuccess()).isTrue();
				assertThat(result.getData()).isNull();
				
				verify(projectBaseService).deleteByPKAndUser(userId, 100);
				verify(projectImagesService, never()).deleteOssObject(anyString(), anyString());
		}
		
		@Test
		void deleteProject_shouldFetchKeyBeforeDbDeleteThenCleanOss() {
				String heroKey = "dev/projects/test-user-123/100/uuid.jpeg";
				when(projectBaseService.selectOneBySlug(userId, "slug-1")).thenReturn(project(100, "slug-1"));
				when(projectImagesService.getHeroImageKey(100)).thenReturn(heroKey);
				when(projectBaseService.deleteByPKAndUser(userId, 100)).thenReturn(true);
				
				BaseVo<Void> result = projectService.deleteProject(userId, "slug-1");
				
				assertThat(result.getIsSuccess()).isTrue();
				
				InOrder inOrder = inOrder(projectImagesService, projectBaseService);
				inOrder.verify(projectImagesService).getHeroImageKey(100);
				inOrder.verify(projectBaseService).deleteByPKAndUser(userId, 100);
				inOrder.verify(projectImagesService).deleteOssObject(heroKey, userId);
				verifyNoInteractions(projectDetailService, projectStacksService);
		}
		
		@Test
		void reorderProject_shouldThrow_whenSlugsInValid() {
				ProjectSortDto dto = new ProjectSortDto(List.of("slug-1", "   "));
				
				assertThatThrownBy(() -> projectService.reorderProject(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("MISSING_PARAM");
				
				verifyNoInteractions(projectBaseService);
		}
		
		@Test
		void reorderProject_shouldThrow_whenSlugRepeated() {
				ProjectSortDto dto = new ProjectSortDto(List.of("slug-1", "slug-1"));
				
				assertThatThrownBy(() -> projectService.reorderProject(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("DUPLICATE_SLUG_IN_REQUEST");
				
				verifyNoInteractions(projectBaseService);
		}
		
		@Test
		void reorderProject_shouldThrow_whenUserNoProject() {
				ProjectSortDto dto = new ProjectSortDto(List.of("slug-1", "slug-2"));
				
				when(projectBaseService.selectList(userId, false)).thenReturn(List.of());
				
				assertThatThrownBy(() -> projectService.reorderProject(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("NO_PROJECTS");
				
				verifyNoMoreInteractions(projectBaseService);
		}
		
		@Test
		void reorderProject_shouldReturnSuccessAndNotUpdate_whenUserHasOnlyOneProject() {
				ProjectSortDto dto = new ProjectSortDto(List.of("slug-1"));
				when(projectBaseService.selectList(userId, false))
								.thenReturn(List.of(project(1, "slug-1")));
				
				BaseVo<Void> result = projectService.reorderProject(userId, dto);
				
				assertThat(result.getIsSuccess()).isTrue();
				
				verify(projectBaseService, never()).updateBatchById(anyList());
		}
		
		@Test
		void reorderProject_shouldThrow_whenUserProjectSizeNotEqualsToDto() {
				ProjectSortDto dto = new ProjectSortDto(List.of("slug-1", "slug-2", "slug-3"));
				List<Project> projectList = List.of(
								project(1, "slug-1"),
								project(2, "slug-2")
				);
				
				when(projectBaseService.selectList(userId, false)).thenReturn(projectList);
				
				assertThatThrownBy(() -> projectService.reorderProject(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("SLUG_MISSING_OR_EXTRA");
				
				verifyNoMoreInteractions(projectBaseService);
		}
		
		@Test
		void reorderProject_shouldThrow_whenUserProjectSlugsMisMatchDto() {
				ProjectSortDto dto = new ProjectSortDto(List.of("slug-1", "slug-2", "slug-3"));
				List<Project> projectList = List.of(
								project(1, "slug-1"),
								project(2, "slug-2"),
								project(3, "slug-4")
				);
				
				when(projectBaseService.selectList(userId, false)).thenReturn(projectList);
				
				assertThatThrownBy(() -> projectService.reorderProject(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("SLUG_MISMATCH");
				
				verifyNoMoreInteractions(projectBaseService);
		}
		
		@Test
		void reorderProject_shouldThrow_whenUpdateFailed() {
				ProjectSortDto dto = new ProjectSortDto(List.of("slug-2", "slug-1"));
				List<Project> projectList = List.of(
								project(1, "slug-1"),
								project(2, "slug-2")
				);
				
				when(projectBaseService.selectList(userId, false)).thenReturn(projectList);
				when(projectBaseService.updateBatchById(anyList())).thenReturn(false);
				
				assertThatThrownBy(() -> projectService.reorderProject(userId, dto))
								.isInstanceOf(BusinessException.class)
								.extracting(ex -> ((BusinessException) ex).getCode())
								.isEqualTo("PROJECT_SORT_UPDATE_FAILED");
				
		}
		
		
		@Test
		void reorderProject_shouldSuccess_whenValidRequest() {
				ProjectSortDto dto = new ProjectSortDto(List.of("slug-2", "slug-1"));
				List<Project> projectList = List.of(
								project(1, "slug-1"),
								project(2, "slug-2")
				);
				
				when(projectBaseService.selectList(userId, false)).thenReturn(projectList);
				when(projectBaseService.updateBatchById(anyList())).thenReturn(true);
				
				BaseVo<Void> result = projectService.reorderProject(userId, dto);
				
				assertThat(result.getIsSuccess()).isTrue();
				
				
				ArgumentCaptor<List<Project>> captor = ArgumentCaptor.forClass(List.class);
				verify(projectBaseService).updateBatchById(captor.capture());
				
				List<Project> updatedProjects = captor.getValue();
				
				assertThat(updatedProjects).hasSize(2);
				Project first = updatedProjects.get(0);
				assertThat(first.getId()).isEqualTo(2);
				assertThat(first.getSortOrder()).isEqualTo(10);
				
				Project second = updatedProjects.get(1);
				assertThat(second.getId()).isEqualTo(1);
				assertThat(second.getSortOrder()).isEqualTo(20);
		}
		
}