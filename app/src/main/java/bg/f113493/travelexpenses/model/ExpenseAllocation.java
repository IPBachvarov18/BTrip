package bg.f113493.travelexpenses.model;

import java.math.BigDecimal;

/**
 * Represents the amount that one participant owes for a specific expense.
 */
public class ExpenseAllocation {
    private final long id;
    private final long expenseId;
    private final long tripId;
    private final long debtorParticipantId;
    private final BigDecimal amount;
    private final String currencyCode;
    private final boolean settled;
    private final String debtorDisplayName;
    private final String payerDisplayName;
    private final String expenseDescription;

    public ExpenseAllocation(
            long id,
            long expenseId,
            long tripId,
            long debtorParticipantId,
            BigDecimal amount,
            String currencyCode,
            boolean settled,
            String debtorDisplayName,
            String payerDisplayName,
            String expenseDescription
    ) {
        this.id = id;
        this.expenseId = expenseId;
        this.tripId = tripId;
        this.debtorParticipantId = debtorParticipantId;
        this.amount = amount;
        this.currencyCode = currencyCode;
        this.settled = settled;
        this.debtorDisplayName = debtorDisplayName;
        this.payerDisplayName = payerDisplayName;
        this.expenseDescription = expenseDescription;
    }

    public long getId() {
        return id;
    }

    public long getExpenseId() {
        return expenseId;
    }

    public long getTripId() {
        return tripId;
    }

    public long getDebtorParticipantId() {
        return debtorParticipantId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public boolean isSettled() {
        return settled;
    }

    public String getDebtorDisplayName() {
        return debtorDisplayName;
    }

    public String getPayerDisplayName() {
        return payerDisplayName;
    }

    public String getExpenseDescription() {
        return expenseDescription;
    }

    public String getListLabel() {
        String statusLabel = settled ? "Статус: покрито" : "Статус: непокрито";
        return debtorDisplayName + " дължи на " + payerDisplayName
                + "\n" + amount.toPlainString() + " " + currencyCode
                + " · " + expenseDescription
                + "\n" + statusLabel;
    }
}
