package com.dayflow.workspace;

/**
 * Workspace authorization roles, ordered from most to least privileged.
 * The rules for what each role may do live in the service layer, not here;
 * this type only mirrors the {@code chk_workspace_members_role} constraint.
 */
public enum WorkspaceRole {

    /** Transfers ownership and deletes the workspace. Exactly one per workspace. */
    OWNER,

    /** Manages members (except owners) and projects, and performs all task operations. */
    ADMIN,

    /** Creates, edits, moves and completes tasks. Cannot manage members or projects. */
    MEMBER
}
