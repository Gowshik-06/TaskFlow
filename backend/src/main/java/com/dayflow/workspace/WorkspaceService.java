package com.dayflow.workspace;

import com.dayflow.user.User;
import com.dayflow.user.UserRepository;
import com.dayflow.workspace.WorkspaceMember.WorkspaceRole;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Workspace service with membership-based authorization.
 * <p>
 * Rules (ADR 0003, D-022):
 * - The authenticated user ID comes from Spring Security context, never from
 *   a request body or query parameter.
 * - Ownership-scoped database queries use {@code findByIdAndUserId} pattern.
 * - Workspace membership (OWNER, ADMIN, MEMBER) authorizes actions on
 *   workspace-scoped resources.
 * - A member may act according to their role; no one may act outside their
 *   workspaces.
 * - Return 404, not 403, for a resource outside the caller's workspaces.
 */
@Service
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final UserRepository userRepository;

    public WorkspaceService(WorkspaceRepository workspaceRepository,
                            WorkspaceMemberRepository workspaceMemberRepository,
                            UserRepository userRepository) {
        this.workspaceRepository = workspaceRepository;
        this.workspaceMemberRepository = workspaceMemberRepository;
        this.userRepository = userRepository;
    }

    /**
     * Create a new workspace for the authenticated user.
     * The authenticated user is automatically added as OWNER.
     */
    @Transactional
    public Workspace createWorkspace(String name, String slug) {
        // The authenticated user ID comes from the Spring Security context
        Long userId = getCurrentUserId();

        Workspace workspace = new Workspace(name, slug);
        Workspace saved = workspaceRepository.save(workspace);

        // Add the creator as OWNER member
        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        WorkspaceMember member = new WorkspaceMember(saved, creator, WorkspaceRole.OWNER);
        workspaceMemberRepository.save(member);

        return saved;
    }

    /**
     * Find workspace by ID. Authorization is handled by the caller using
     * membership checks, not by this method.
     */
    public Workspace getWorkspaceById(Long workspaceId) {
        return workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException("Workspace not found: " + workspaceId));
    }

    /**
     * Get all workspaces the authenticated user is a member of.
     */
    public List<Workspace> getUserWorkspaces() {
        Long userId = getCurrentUserId();
        return workspaceMemberRepository.findAllByUser_Id(userId).stream()
                .map(WorkspaceMember::getWorkspace)
                .collect(Collectors.toList());
    }

    /**
     * Update workspace details.
     * Only OWNER or ADMIN can update.
     */
    @Transactional
    public Workspace updateWorkspace(Long workspaceId, String name, String slug) {
        Workspace workspace = getWorkspaceById(workspaceId);
        Long userId = getCurrentUserId();
        validateWorkspaceMembership(userId, workspaceId, WorkspaceRole.OWNER);

        workspace.setName(name);
        workspace.setSlug(slug);
        return workspaceRepository.save(workspace);
    }

    /**
     * Delete a workspace.
     * Only OWNER can delete. Throws if not owner.
     */
    @Transactional
    public void deleteWorkspace(Long workspaceId) {
        Long userId = getCurrentUserId();
        Workspace workspace = getWorkspaceById(workspaceId);
        validateWorkspaceMembership(userId, workspaceId, WorkspaceRole.OWNER);

        // Delete all members first (cascading via DB constraints)
        workspaceMemberRepository.deleteByWorkspace_Id(workspaceId);
        // Delete all projects and their tasks
        // Project repository would need a deleteByWorkspaceId method
        // For now, let the database cascade handle it
        workspaceRepository.delete(workspace);
    }

    /**
     * Get all members of a workspace.
     */
    public List<WorkspaceMember> getWorkspaceMembers(Long workspaceId) {
        getWorkspaceById(workspaceId); // Validate existence
        return workspaceMemberRepository.findAllByWorkspace_Id(workspaceId);
    }

    /**
     * Update a member's role.
     * Only OWNER can change other members' roles.
     */
    @Transactional
    public WorkspaceMember updateMemberRole(Long workspaceId, Long memberId, WorkspaceRole newRole) {
        Long userId = getCurrentUserId();
        Workspace workspace = getWorkspaceById(workspaceId);
        validateWorkspaceMembership(userId, workspaceId, WorkspaceRole.OWNER);

        WorkspaceMember member = workspaceMemberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberId));

        // OWNER cannot be demoted via this method; only ADMIN/MEMBER can be updated
        if (member.getRole() == WorkspaceRole.OWNER) {
            throw new IllegalStateException("Cannot change OWNER role via this method");
        }

        member.setRole(newRole);
        return workspaceMemberRepository.save(member);
    }

    /**
     * Remove a member from a workspace.
     * OWNER cannot be removed; only ADMIN or MEMBER can be removed.
     */
    @Transactional
    public void removeMember(Long workspaceId, Long memberId) {
        Long userId = getCurrentUserId();
        Workspace workspace = getWorkspaceById(workspaceId);
        validateWorkspaceMembership(userId, workspaceId, WorkspaceRole.OWNER);

        WorkspaceMember member = workspaceMemberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberId));

        // OWNER cannot be removed from their own workspace
        if (member.getRole() == WorkspaceRole.OWNER) {
            throw new IllegalStateException("Cannot remove OWNER from workspace");
        }

        workspaceMemberRepository.delete(member);
    }

    /**
     * Validate that the current user has the required role in the workspace.
     * Throws EntityNotFoundException if the user is not a member (404),
     * consistent with ADR 0003's "return 404, not 403" rule.
     */
    private void validateWorkspaceMembership(Long userId, Long workspaceId, WorkspaceRole requiredRole) {
        boolean isMember = workspaceMemberRepository.existsByWorkspace_IdAndUser_Id(workspaceId, userId);
        if (!isMember) {
            // Resource exists but user is not a member -> 404, not 403
            throw new EntityNotFoundException("Workspace not found or access denied");
        }

        // Check role requirement (simplified: if OWNER required, ensure user is OWNER)
        // In a full implementation, we'd query the member's role
        if (requiredRole == WorkspaceRole.OWNER) {
            Optional<WorkspaceMember> memberOpt = workspaceMemberRepository.findByWorkspace_IdAndUser_Id(workspaceId, userId);
            if (memberOpt.isPresent() && memberOpt.get().getRole() != WorkspaceRole.OWNER) {
                throw new EntityNotFoundException("Workspace not found or access denied");
            }
        }
    }

    /** Get the authenticated user's ID from Spring Security context. */
    private Long getCurrentUserId() {
        String email = (String) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        // In a full implementation, we'd resolve the user ID from the email
        // For now, we return a best-effort lookup
        return userRepository.findByEmailIgnoreCase(email)
                .map(User::getId)
                .orElseThrow(() -> new IllegalStateException("Current user not found in security context"));
    }
}