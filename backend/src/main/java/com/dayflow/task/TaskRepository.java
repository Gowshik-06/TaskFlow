package com.dayflow.task;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Task lookups are always scoped by workspace. `createdBy` and `user_id` are
 * never part of an access predicate (D-022).
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    Optional<Task> findByIdAndWorkspace_Id(Long id, Long workspaceId);

    Page<Task> findAllByWorkspace_Id(Long workspaceId, Pageable pageable);

    Page<Task> findAllByWorkspace_IdAndProject_Id(
            Long workspaceId, Long projectId, Pageable pageable);

    /** Board column ordering; matches idx_tasks_project_board. */
    List<Task> findAllByProject_IdAndStatusOrderByBoardPositionAscIdAsc(
            Long projectId, TaskStatus status);
}
