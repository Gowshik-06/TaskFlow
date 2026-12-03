package com.dayflow.task;

/** Task state, mapped one-to-one onto the Kanban columns (AGENTS.md §5.9). */
public enum TaskStatus {

    /** Board column "To Do". */
    PENDING,

    /** Board column "In Progress". */
    IN_PROGRESS,

    /** Board column "Done". */
    COMPLETED
}
