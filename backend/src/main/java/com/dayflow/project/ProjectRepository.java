package com.dayflow.project;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Every query is scoped by workspace. There is deliberately no unscoped
 * {@code findById} usage in the service layer: a project outside the caller's
 * workspace must be indistinguishable from one that does not exist.
 */
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByIdAndWorkspace_Id(Long id, Long workspaceId);

    Page<Project> findAllByWorkspace_Id(Long workspaceId, Pageable pageable);

    boolean existsByWorkspace_IdAndNameIgnoreCase(Long workspaceId, String name);
}
