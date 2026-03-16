package com.deloitte.issuetracking.userservice.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Role {

    PROJECT_OWNER("project owner"),
    ASSIGNEE("assignee");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static Role from(String value) {
        if (value == null) {
            throw new IllegalArgumentException("role must not be null");
        }
        String normalized = value.trim().toLowerCase();
        for (Role role : values()) {
            if (role.label.equals(normalized) || role.name().toLowerCase().equals(normalized)) {
                return role;
            }
        }
        throw new IllegalArgumentException(
                "Invalid value for 'role': must be 'project owner' or 'assignee', got: '" + value + "'");
    }
}
