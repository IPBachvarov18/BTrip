package bg.f113493.travelexpenses.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.data.ExpenseAllocationRecord;

/**
 * Calculates how one expense is split between selected participants.
 */
public class ExpenseAllocationCalculator {

    public List<ExpenseAllocationRecord> calculateSelectedParticipantAllocations(
            List<Long> sharedParticipantIds,
            long payerParticipantId,
            BigDecimal euroAmount
    ) {
        List<ExpenseAllocationRecord> allocationRecords = new ArrayList<>();
        List<Long> debtorParticipantIds = collectDebtorParticipantIds(sharedParticipantIds, payerParticipantId);
        int debtorCount = debtorParticipantIds.size();
        if (debtorCount <= 0) {
            return allocationRecords;
        }

        int participantCount = debtorCount + 1;
        BigDecimal participantShare = euroAmount.divide(BigDecimal.valueOf(participantCount), 2, RoundingMode.HALF_UP);
        BigDecimal totalDebtAmount = euroAmount.subtract(participantShare);
        BigDecimal assignedDebtAmount = BigDecimal.ZERO;
        int processedDebtors = 0;

        for (Long debtorParticipantId : debtorParticipantIds) {
            processedDebtors++;
            BigDecimal allocationAmount = participantShare;
            if (processedDebtors == debtorCount) {
                allocationAmount = totalDebtAmount.subtract(assignedDebtAmount);
            }
            assignedDebtAmount = assignedDebtAmount.add(allocationAmount);
            allocationRecords.add(new ExpenseAllocationRecord(debtorParticipantId, allocationAmount));
        }

        return allocationRecords;
    }

    private List<Long> collectDebtorParticipantIds(List<Long> sharedParticipantIds, long payerParticipantId) {
        List<Long> debtorParticipantIds = new ArrayList<>();
        if (sharedParticipantIds == null) {
            return debtorParticipantIds;
        }

        for (Long sharedParticipantId : sharedParticipantIds) {
            if (sharedParticipantId != null
                    && sharedParticipantId.longValue() != payerParticipantId
                    && !debtorParticipantIds.contains(sharedParticipantId)) {
                debtorParticipantIds.add(sharedParticipantId);
            }
        }

        return debtorParticipantIds;
    }
}
