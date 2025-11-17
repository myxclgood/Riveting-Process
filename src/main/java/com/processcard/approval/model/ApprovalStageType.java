package com.processcard.approval.model;

public enum ApprovalStageType {
    PROCESS_ENGINEER("ROLE_PROCESS_ENGINEER"),
    QUALITY_LEAD("ROLE_QUALITY_LEAD"),
    PRODUCTION_MANAGER("ROLE_PRODUCTION_MANAGER");

    private final String roleName;

    ApprovalStageType(String roleName) {
        this.roleName = roleName;
    }

    public String getRoleName() {
        return roleName;
    }
}
