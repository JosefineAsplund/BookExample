package library.model;

public enum NotificationType {
    LOAN_REMINDER("loan_reminder"),
    OVERDUE_WARNING("overdue_warning"),
    ACCOUNT_SUSPENDED("account_suspended"),
    CUSTOM("custom");

    private final String dbValue;

    NotificationType(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }
}