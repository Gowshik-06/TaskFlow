package com.dayflow.workspace;

import com.dayflow.user.User;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/workspaces")
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @Autowired
    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    /** POST /api/v1/workspaces — Create a new workspace */
    @PostMapping
    public ResponseEntity<Workspace> createWorkspace(@Valid @RequestBody WorkspaceCreateRequest request) {
        Workspace workspace = workspaceService.createWorkspace(request.getName(), request.getSlug());
        return ResponseEntity.status(201).body(workspace);
    }

    /** GET /api/v1/workspaces — List workspaces for authenticated user */
    @GetMapping
    public ResponseEntity<List<Workspace>> getUserWorkspaces() {
        List<Workspace> workspaces = workspaceService.getUserWorkspaces();
        return ResponseEntity.ok(workspaces);
    }

    /** GET /api/v1/workspaces/{id} — Get workspace details */
    @GetMapping("/{id}")
    public ResponseEntity<Workspace> getWorkspaceById(@PathVariable Long id) {
        Workspace workspace = workspaceService.getWorkspaceById(id);
        return ResponseEntity.ok(workspace);
    }

    /** PUT /api/v1/workspaces/{id} — Update workspace details */
    @PutMapping("/{id}")
    public ResponseEntity<Workspace> updateWorkspace(@PathVariable Long id,
                                                     @Valid @RequestBody WorkspaceUpdateRequest request) {
        Workspace workspace = workspaceService.updateWorkspace(id, request.getName(), request.getSlug());
        return ResponseEntity.ok(workspace);
    }

    /** DELETE /api/v1/workspaces/{id} — Delete workspace */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkspace(@PathVariable Long id) {
        workspaceService.deleteWorkspace(id);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/v1/workspaces/{id}/members — List workspace members */
    @GetMapping("/{id}/members")
    public ResponseEntity<List<WorkspaceMemberDto>> getWorkspaceMembers(@PathVariable Long id) {
        List<WorkspaceMember> members = workspaceService.getWorkspaceMembers(id);
        List<WorkspaceMemberDto> dtos = members.stream()
                .map(m -> new WorkspaceMemberDto(m.getUser().getId(), m.getUser().getEmail(),
                        m.getUser().getFullName(), m.getRole()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /** PUT /api/v1/workspaces/{id}/members/{memberId}/role — Update member role */
    @PutMapping("/{id}/members/{memberId}/role")
    public ResponseEntity<WorkspaceMemberDto> updateMemberRole(@PathVariable Long id,
                                                             @PathVariable Long memberId,
                                                             @Valid @RequestBody RoleUpdateRequest request) {
        WorkspaceMember member = workspaceService.updateMemberRole(id, memberId, request.getRole());
        User user = member.getUser();
        WorkspaceMemberDto dto = new WorkspaceMemberDto(user.getId(), user.getEmail(),
                user.getFullName(), member.getRole());
        return ResponseEntity.ok(dto);
    }

    /** DELETE /api/v1/workspaces/{id}/members/{memberId} — Remove member */
    @DeleteMapping("/{id}/members/{memberId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long id, @PathVariable Long memberId) {
        workspaceService.removeMember(id, memberId);
        return ResponseEntity.noContent().build();
    }

    /** DTOs for request/response */

    public static class WorkspaceCreateRequest {
        private String name;
        private String slug;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getSlug() { return slug; }
        public void setSlug(String slug) { this.slug = slug; }
    }

    public static class WorkspaceUpdateRequest {
        private String name;
        private String slug;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getSlug() { return slug; }
        public void setSlug(String slug) { this.slug = slug; }
    }

    public static class RoleUpdateRequest {
        private WorkspaceRole role;

        public WorkspaceRole getRole() { return role; }
        public void setRole(WorkspaceRole role) { this.role = role; }
    }

    public static class WorkspaceMemberDto {
        private Long userId;
        private String email;
        private String fullName;
        private WorkspaceRole role;

        public WorkspaceMemberDto() {}

        public WorkspaceMemberDto(Long userId, String email, String fullName, WorkspaceRole role) {
            this.userId = userId;
            this.email = email;
            this.fullName = fullName;
            this.role = role;
        }

        public Long getUserId() { return userId; }
        public String getEmail() { return email; }
        public String getFullName() { return fullName; }
        public WorkspaceRole getRole() { return role; }
    }
}