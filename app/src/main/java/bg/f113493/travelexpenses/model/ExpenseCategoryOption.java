package bg.f113493.travelexpenses.model;

/**
 * Represents one expense category that can be selected for expenses and statistics.
 */
public class ExpenseCategoryOption {
    private final long id;
    private final String code;
    private final String displayName;

    public ExpenseCategoryOption(long id, String code, String displayName) {
        this.id = id;
        this.code = code;
        this.displayName = displayName;
    }

    public long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }
}
