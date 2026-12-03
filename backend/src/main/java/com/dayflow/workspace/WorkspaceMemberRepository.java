package com.dayflow.workspace;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * The single entry point for workspace authorization. Callers resolve a
 * membership before touching any workspace-scoped row; a missing membership
 * and a missing resource must be indistinguishable to the client (404).
 */
public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, Long> {

    Optional<WorkspaceMember> findByWorkspace_IdAndUser_Id(Long workspaceId, Long userId);

    boolean existsByWorkspace_IdAndUser_Id(Long workspaceId, Long userId);

    List<WorkspaceMember> findAllByWorkspace_Id(Long workspaceId);

    List<WorkspaceMember> findAllByUser_Id(Long userId);
}
