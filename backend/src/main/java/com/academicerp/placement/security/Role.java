package com.academicerp.placement.security;

/** Application roles. Spring authorities are these names prefixed with "ROLE_". */
public enum Role {
    ADMIN,
    USER;

    public String authority() {
        return "ROLE_" + name();
    }
}
