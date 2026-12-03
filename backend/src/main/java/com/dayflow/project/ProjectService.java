package com.dayflow.project;

import com.dayflow.user.User;
import com.dayflow.user.UserRepository;
import com.dayflow.workspace.Workspace;
import com.dayflow.workspace.WorkspaceMember;
import com.dayflow.workspace.WorkspaceMember.WorkspaceRole;
import com.dayflow.workspace.WorkspaceRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Project service with workspace-level authorization.
 * <p>
 * Rules (ADR 0003, D-022):
 * - Projects are scoped to a workspace.
 * - The authenticated user ID comes from Spring Security context.
 * - Only workspace members can create/ view/ update/ delete projects.
 * - Role-based access: OWNER can all, ADMIN can manage projects and tasks,
 *   MEMBER can view and add tasks.
 * - Database enforces workspace isolation via composite unique key (id, workspace_id).
 */
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository,
                          WorkspaceRepository workspaceRepository,
                          WorkspaceMemberRepository workspaceMemberRepository,
                          UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.workspaceRepository = workspaceRepository;
        this.workspaceMemberRepository = workspaceMemberRepository;
        this.userRepository = userRepository;
    }

    /**
     * Create a new project within a workspace.
     * The authenticated user must be a member of the workspace.
     */
    @Transactional
    public Project createProject(Long workspaceId, String name, String description) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException("Workspace not found: " + workspaceId));

        Long userId = getCurrentUserId();
        validateWorkspaceMembership(userId, workspaceId);

        Project project = new Project(workspace, name);
        project.setDescription(description);
        return projectRepository.save(project);
    }

    /**
     * Find a project by ID within a workspace.
     * Project ID is composite (id, workspace_id).
     */
    public Project getProjectByIdAndWorkspace(Long projectId, Long workspaceId) {
        return projectRepository.findByIdAndWorkspace_Id(projectId, workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Project not found: " + projectId + " in workspace " + workspaceId));
    }

    /**
     * Get all projects for a workspace, optionally filtered by archived status.
     */
    public List<Project> getProjectsByWorkspace(Long workspaceId, boolean includeArchived) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException("Workspace not found: " + workspaceId));
        validateWorkspaceMembership(getCurrentUserId(), workspaceId);

        if (includeArchived) {
            return projectRepository.findAllByWorkspace_Id(workspaceId);
        } else {
            return projectRepository.findByWorkspace_IdAndArchivedFalse(workspaceId);
        }
    }

    /**
     * Update a project.
     * Only OWNER or ADMIN can update.
     */
    @Transactional
    public Project updateProject(Long workspaceId, Long projectId, String name, String description, boolean archived) {
        Project project = getProjectByIdAndWorkspace(projectId, workspaceId);

        Long userId = getCurrentUserId();
        validateWorkspaceRole(userId, workspaceId, WorkspaceRole.OWNER, WorkspaceRole.ADMIN);

        project.setName(name);
        project.setDescription(description);
        project.setArchived(archived);
        return projectRepository.save(project);
    }

    /**
     * Archive a project.
     * Only OWNER or ADMIN can archive.
     */
    @Transactional
    public Project archiveProject(Long workspaceId, Long projectId) {
        return updateProject(workspaceId, projectId, null, null, true);
    }

    /**
     * Restore an archived project.
     * Only OWNER or ADMIN can restore.
     */
    @Transactional
    public Project restoreProject(Long workspaceId, Long projectId) {
        return updateProject(workspaceId, projectId, null, null, false);
    }

    /**
     * Delete a project.
     * Only OWNER can delete. Cascades to tasks via DB constraint.
     */
    @Transactional
    public void deleteProject(Long workspaceId, Long projectId) {
        Long userId = getCurrentUserId();
        validateWorkspaceRole(userId, workspaceId, WorkspaceRole.OWNER);

        Project project = getProjectByIdAndWorkspace(projectId, workspaceId);
        projectRepository.delete(project);
    }

    /**
     * Get all members of a workspace who can be assigned to tasks.
     */
    public List<WorkspaceMember> getAssignableMembers(Long workspaceId) {
        getWorkspaceById(workspaceId); // Validate existence
        return workspaceMemberRepository.findAllByWorkspace_Id(workspaceId);
    }

    /**
     * Validate that the current user is a member of the workspace.
     * Throws EntityNotFoundException if not a member (404 per ADR 0003).
     */
    private void validateWorkspaceMembership(Long userId, Long workspaceId) {
        boolean isMember = workspaceMemberRepository.existsByWorkspace_IdAndUser_Id(workspaceId, userId);
        if (!isMember) {
            throw new EntityNotFoundException("Workspace not found or access denied");
        }
    }

    /**
     * Validate that the current user has the required minimum role in the workspace.
     */
    private void validateWorkspaceRole(Long userId, Long workspaceId, WorkspaceRole requiredRole, WorkspaceRole... allowedRoles) {
        validateWorkspaceMembership(userId, workspaceId);

        Optional<WorkspaceMember> memberOpt = workspaceMemberRepository.findByWorkspace_IdAndUser_Id(workspaceId, userId);
        if (memberOpt.isPresent()) {
            WorkspaceRole userRole = memberOpt.get().getRole();
            boolean hasAllowedRole = false;
            for (WorkspaceRole allowed : allowedRoles) {
                if (userRole.equals(allowed)) {
                    hasAllowedRole = true;
                    break;
                }
            }
            if (!hasAllowedRole) {
                throw new EntityNotFoundException("Workspace not found or access denied");
            }
        } else {
            throw new EntityNotFoundException("Workspace not found or access denied");
        }
    }

    /** Get the authenticated user's ID from Spring Security context. */
    private Long getCurrentUserId() {
        String email = (String) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return userRepository.findByEmailIgnoreCase(email)
                .map(User::getId)
                .orElseThrow(() -> new IllegalStateException("Current user not found in security context"));
    }

    /** Get workspace by ID for internal use. */
    private Workspace getWorkspaceById(Long workspaceId) {
        return workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException("Workspace not found: " + workspaceId));
    }
}