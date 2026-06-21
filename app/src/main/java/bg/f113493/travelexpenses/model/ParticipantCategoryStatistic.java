package bg.f113493.travelexpenses.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Represents one participant's amount and percentage in a selected category.
 */
public class ParticipantCategoryStatistic {
    private final long participantId;
    private final String participantDisplayName;
    private final BigDecimal amount;
    private final BigDecimal percentage;

    public ParticipantCategoryStatistic(
            long participantId,
            String participantDisplayName,
            BigDecimal amount,
            BigDecimal totalAmount
    ) {
        this.participantId = participantId;
        this.participantDisplayName = participantDisplayName;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.percentage = calculatePercentage(amount, totalAmount);
    }

    public long getParticipantId() {
        return participantId;
    }

    public String getParticipantDisplayName() {
        return participantDisplayName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public String getListLabel() {
        return "👤 " + participantDisplayName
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
