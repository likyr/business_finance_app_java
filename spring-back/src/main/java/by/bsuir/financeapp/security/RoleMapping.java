package by.bsuir.financeapp.security;

public final class RoleMapping {

    private RoleMapping() {
    }

    public static String toSpringRole(String dbRole) {
        if (dbRole != null && "Admin".equalsIgnoreCase(dbRole)) {
            return "ROLE_ADMIN";
        }
        return "ROLE_USER";
    }
}
