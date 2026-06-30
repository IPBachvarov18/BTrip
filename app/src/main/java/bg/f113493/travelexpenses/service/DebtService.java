package bg.f113493.travelexpenses.service;

import android.content.Context;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import bg.f113493.travelexpenses.data.DebtRepository;
import bg.f113493.travelexpenses.model.ExpenseAllocation;

/**
 * Holds business rules for debt totals and settlement.
 */
public class DebtService {
    private static final String SETTLED_NOTE = "Settled in the mobile app.";

    private final DebtRepository debtRepository;

    public DebtService(Context context) {
        debtRepository = new DebtRepository(context);
    }

    public BigDecimal getOpenDebtTotalForTrip(long tripId) {
        BigDecimal totalOpenDebtAmount = BigDecimal.ZERO;
        List<ExpenseAllocation> openAllocations = debtRepository.getOpenDebtAllocationsForTrip(tripId);
        for (ExpenseAllocation allocation : openAllocations) {
            totalOpenDebtAmount = totalOpenDebtAmount.add(allocation.getAmount());
        }
        return totalOpenDebtAmount.setScale(2, RoundingMode.HALF_UP);
    }

    public void markAllocationAsSettled(long allocationId) {
        debtRepository.updateAllocationAsSettled(allocationId, System.currentTimeMillis(), SETTLED_NOTE);
    }
}
