package bg.f113493.travelexpenses.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Represents one expense category's total amount and percentage share.
 */
public class CategorySpendingStatistic {
    private final String categoryName;
    private final BigDecimal amount;
    private final BigDecimal percentage;

    public CategorySpendingStatistic(
            String categoryName,
            BigDecimal amount,
            BigDecimal totalAmount
    ) {
        this.categoryName = categoryName;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.percentage = calculatePercentage(amount, totalAmount);
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public String getListLabel() {
        return "📂 " + categoryName
                + "\n💶 " + amount.toPlainString() + " EUR"
                + " · " + percentage.toPlainString() + "%";
    }

    private BigDecimal calculatePercentage(BigDecimal amount, BigDecimal totalAmount) {
        if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        }

        return amount
                .multiply(BigDecimal.valueOf(100))
                .divide(totalAmount, 1, RoundingMode.HALF_UP);
    }
}
