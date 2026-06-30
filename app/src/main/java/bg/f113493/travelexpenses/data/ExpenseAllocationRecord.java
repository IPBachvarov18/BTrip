package bg.f113493.travelexpenses.data;

import java.math.BigDecimal;


public class ExpenseAllocationRecord {
    private final long debtorParticipantId;
    private final BigDecimal amount;

    public ExpenseAllocationRecord(long debtorParticipantId, BigDecimal amount) {
        this.debtorParticipantId = debtorParticipantId;
        this.amount = amount;
    }

    public long getDebtorParticipantId() {
        return debtorParticipantId;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
