package com.dayflow.project;

import com.dayflow.user.User;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for project management.
 * All endpoints are scoped to a workspace and enforce membership authorization.
 */
@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/projects")
public class ProjectController {

    private final ProjectService projectService;

    @Autowired
    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** POST /api/v1/workspaces/{workspaceId}/projects — Create a new project */
    @PostMapping
    public ResponseEntity<Project> createProject(@PathVariable Long workspaceId,
                                                 @Valid @RequestBody ProjectCreateRequest request) {
        Project project = projectService.createProject(workspaceId, request.getName(), request.getDescription());
        return ResponseEntity.status(201).body(project);
    }

    /** GET /api/v1/workspaces/{workspaceId}/projects — List projects in a workspace */
    @GetMapping
    public ResponseEntity<List<ProjectDto>> getProjects(@PathVariable Long workspaceId,
                                                        @RequestParam(defaultValue = "false") boolean includeArchived) {
        List<Project> projects = projectService.getProjectsByWorkspace(workspaceId, includeArchived);
        List<ProjectDto> dtos = projects.stream()
                .map(p -> new ProjectDto(p.getId(), p.getName(), p.getDescription(),
                        p.isArchived(), p.getCreatedAt(), p.getUpdatedAt()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /** GET /api/v1/workspaces/{workspaceId}/projects/{projectId} — Get project details */
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectDto> getProject(@PathVariable Long workspaceId,
                                                 @PathVariable Long projectId) {
        Project project = projectService.getProjectByIdAndWorkspace(projectId, workspaceId);
        User owner = project.getWorkspace().getOwner(); // Would need getter
        ProjectDto dto = new ProjectDto(project.getId(), project.getName(),
                project.getDescription(), project.isArchived(), project.getCreatedAt(), project.getUpdatedAt());
        return ResponseEntity.ok(dto);
    }

    /** PUT /api/v1/workspaces/{workspaceId}/projects/{projectId} — Update project */
    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectDto> updateProject(@PathVariable Long workspaceId,
                                                    @PathVariable Long projectId,
                                                    @Valid @RequestBody ProjectUpdateRequest request) {
        Project project = projectService.updateProject(workspaceId, projectId, request.getName(),
                request.getDescription(), request.isArchived());
        ProjectDto dto = new ProjectDto(project.getId(), project.getName(), project.getDescription(),
                project.isArchived(), project.getCreatedAt(), project.getUpdatedAt());
        return ResponseEntity.ok(dto);
    }

    /** DELETE /api/v1/workspaces/{workspaceId}/projects/{projectId} — Delete project */
    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long workspaceId,
                                              @PathVariable Long projectId) {
        projectService.deleteProject(workspaceId, projectId);
        return ResponseEntity.noContent().build();
    }

    /** PUT /api/v1/workspaces/{workspaceId}/projects/{projectId}/archive — Archive project */
    @PutMapping("/{projectId}/archive")
    public ResponseEntity<ProjectDto> archiveProject(@PathVariable Long workspaceId,
                                                     @PathVariable Long projectId) {
        Project project = projectService.archiveProject(workspaceId, projectId);
        ProjectDto dto = new ProjectDto(project.getId(), project.getName(), project.getDescription(),
                project.isArchived(), project.getCreatedAt(), project.getUpdatedAt());
        return ResponseEntity.ok(dto);
    }

    /** PUT /api/v1/workspaces/{workspaceId}/projects/{projectId}/restore — Restore project */
    @PutMapping("/{projectId}/restore")
    public ResponseEntity<ProjectDto> restoreProject(@PathVariable Long workspaceId,
                                                     @PathVariable Long projectId) {
        Project project = projectService.restoreProject(workspaceId, projectId);
        ProjectDto dto = new ProjectDto(project.getId(), project.getName(), project.getDescription(),
                project.isArchived(), project.getCreatedAt(), project.getUpdatedAt());
        return ResponseEntity.ok(dto);
    }

    /** GET /api/v1/workspaces/{workspaceId}/projects/{projectId}/members — List assignable members */
    @GetMapping("/{projectId}/members")
    public ResponseEntity<List<WorkspaceMemberDto>> getAssignableMembers(@PathVariable Long workspaceId,
                                                                       @PathVariable Long projectId) {
        List<WorkspaceMember> members = projectService.getAssignableMembers(workspaceId);
        List<WorkspaceMemberDto> dtos = members.stream()
                .map(m -> new WorkspaceMemberDto(m.getUser().getId(), m.getUser().getEmail(),
                        m.getUser().getFullName(), m.getRole()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /** DTOs for request/response */

    public static class ProjectCreateRequest {
        private String name;
        private String description;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class ProjectUpdateRequest {
        private String name;
        private String description;
        private boolean archived;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public boolean isArchived() { return archived; }
        public void setArchived(boolean archived) { this.archived = archived; }
    }

    public static class ProjectDto {
        private Long id;
        private String name;
        private String description;
        private boolean archived;
        private java.time.Instant createdAt;
        private java.time.Instant updatedAt;

        public ProjectDto() {}

        public ProjectDto(Long id, String name, String description, boolean archived,
                          java.time.Instant createdAt, java.time.Instant updatedAt) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.archived = archived;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public boolean isArchived() { return archived; }
        public java.time.Instant getCreatedAt() { return createdAt; }
        public java.time.Instant getUpdatedAt() { return updatedAt; }
    }
}