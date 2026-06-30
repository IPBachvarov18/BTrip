package bg.f113493.travelexpenses.service;

import android.content.Context;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import bg.f113493.travelexpenses.data.StatisticsRepository;
import bg.f113493.travelexpenses.model.CategorySpendingStatistic;
import bg.f113493.travelexpenses.model.ParticipantCategoryStatistic;

/**
 * Coordinates statistics data and total calculations for the statistics screen.
 */
public class StatisticsService {
    private final StatisticsRepository statisticsRepository;

    public StatisticsService(Context context) {
        statisticsRepository = new StatisticsRepository(context);
    }

    public List<CategorySpendingStatistic> getCategoryStatisticsForTrip(long tripId, String paymentMethodCode) {
        return statisticsRepository.getCategoryStatisticsForTrip(tripId, paymentMethodCode);
    }

    public List<CategorySpendingStatistic> getCategoryShareStatisticsForParticipant(
            long tripId,
            long participantId,
            String paymentMethodCode
    ) {
        return statisticsRepository.getCategoryShareStatisticsForParticipant(tripId, participantId, paymentMethodCode);
    }

    public List<ParticipantCategoryStatistic> getPaidStatisticsForTripCategory(
            long tripId,
            long categoryId,
            String paymentMethodCode
    ) {
        return statisticsRepository.getPaidStatisticsForTripCategory(tripId, categoryId, paymentMethodCode);
    }

    public List<ParticipantCategoryStatistic> getShareStatisticsForTripCategory(
            long tripId,
            long categoryId,
            String paymentMethodCode
    ) {
        return statisticsRepository.getShareStatisticsForTripCategory(tripId, categoryId, paymentMethodCode);
    }

    public BigDecimal calculateCategoryTotalAmount(List<CategorySpendingStatistic> statistics) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CategorySpendingStatistic statistic : statistics) {
            totalAmount = totalAmount.add(statistic.getAmount());
        }
        return totalAmount.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateParticipantTotalAmount(List<ParticipantCategoryStatistic> statistics) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (ParticipantCategoryStatistic statistic : statistics) {
            totalAmount = totalAmount.add(statistic.getAmount());
        }
        return totalAmount.setScale(2, RoundingMode.HALF_UP);
    }
}
