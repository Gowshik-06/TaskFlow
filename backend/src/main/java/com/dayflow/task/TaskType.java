package com.dayflow.task;

/**
 * Academic task kinds. They live on the central {@code tasks} table rather
 * than in a second task subsystem (AGENTS.md §5.5).
 */
public enum TaskType {

    GENERAL,
    ASSIGNMENT,
    EXAMINATION,
    PROJECT,
    LAB_RECORD,
    SEMINAR
}
