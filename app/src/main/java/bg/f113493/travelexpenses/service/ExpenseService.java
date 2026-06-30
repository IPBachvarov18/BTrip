package bg.f113493.travelexpenses.service;

import android.content.Context;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import bg.f113493.travelexpenses.data.ExpenseAllocationRecord;
import bg.f113493.travelexpenses.data.ExpenseRepository;

/**
 * Coordinates expense use cases before data is stored in SQLite.
 */
public class ExpenseService {
    private static final String PRIMARY_CURRENCY_CODE = "EUR";

    private final ExpenseRepository expenseRepository;
    private final ExpenseAllocationCalculator expenseAllocationCalculator;

    public ExpenseService(Context context) {
        expenseRepository = new ExpenseRepository(context);
        expenseAllocationCalculator = new ExpenseAllocationCalculator();
    }

    public long createExpenseWithSelectedParticipants(
            long tripId,
            long payerParticipantId,
            String categoryCode,
            String categoryName,
            String description,
            BigDecimal originalAmount,
            String originalCurrencyCode,
            String paymentMethodCode,
            BigDecimal exchangeRateToEuro,
            List<Long> sharedParticipantIds
    ) {
        BigDecimal euroAmount = convertToPrimaryCurrency(originalAmount, exchangeRateToEuro);
        List<ExpenseAllocationRecord> allocationRecords = expenseAllocationCalculator.calculateSelectedParticipantAllocations(
                sharedParticipantIds,
                payerParticipantId,
                euroAmount
        );

        return expenseRepository.createExpenseWithAllocations(
                tripId,
                payerParticipantId,
                categoryCode,
                categoryName,
                description,
                originalAmount,
                originalCurrencyCode,
                paymentMethodCode,
                euroAmount,
                PRIMARY_CURRENCY_CODE,
                exchangeRateToEuro,
                allocationRecords
        );
    }

    public void updateExpenseWithSelectedParticipants(
            long expenseId,
            long tripId,
            long payerParticipantId,
            String categoryCode,
            String categoryName,
            String description,
            BigDecimal originalAmount,
            String originalCurrencyCode,
            String paymentMethodCode,
            BigDecimal exchangeRateToEuro,
            List<Long> sharedParticipantIds
    ) {
        BigDecimal euroAmount = convertToPrimaryCurrency(originalAmount, exchangeRateToEuro);
        List<ExpenseAllocationRecord> allocationRecords = expenseAllocationCalculator.calculateSelectedParticipantAllocations(
                sharedParticipantIds,
                payerParticipantId,
                euroAmount
        );

        expenseRepository.updateExpenseWithAllocations(
                expenseId,
                tripId,
                payerParticipantId,
                categoryCode,
                categoryName,
                description,
                originalAmount,
                originalCurrencyCode,
                paymentMethodCode,
                euroAmount,
                PRIMARY_CURRENCY_CODE,
                exchangeRateToEuro,
                allocationRecords
        );
    }

    public void deleteExpense(long expenseId) {
        expenseRepository.deleteExpense(expenseId);
    }

    private BigDecimal convertToPrimaryCurrency(BigDecimal originalAmount, BigDecimal exchangeRateToEuro) {
        return originalAmount.multiply(exchangeRateToEuro).setScale(2, RoundingMode.HALF_UP);
    }
}
