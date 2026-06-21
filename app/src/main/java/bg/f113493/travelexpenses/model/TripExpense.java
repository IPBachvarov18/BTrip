package bg.f113493.travelexpenses.model;

import java.math.BigDecimal;

/**
 * Represents one real payment made by a trip participant.
 */
public class TripExpense {
    private final long id;
    private final long tripId;
    private final long payerParticipantId;
    private final String categoryCode;
    private final String description;
    private final String categoryName;
    private final String payerDisplayName;
    private final BigDecimal originalAmount;
    private final String originalCurrencyCode;
    private final String paymentMethodCode;
    private final BigDecimal payerAmount;
    private final String payerCurrencyCode;
    private final BigDecimal exchangeRateToPayerCurrency;

    public TripExpense(
            long id,
            long tripId,
            long payerParticipantId,
            String categoryCode,
            String description,
            String categoryName,
            String payerDisplayName,
            BigDecimal originalAmount,
            String originalCurrencyCode,
            String paymentMethodCode,
            BigDecimal payerAmount,
            String payerCurrencyCode,
            BigDecimal exchangeRateToPayerCurrency
    ) {
        this.id = id;
        this.tripId = tripId;
        this.payerParticipantId = payerParticipantId;
        this.categoryCode = categoryCode;
        this.description = description;
        this.categoryName = categoryName;
        this.payerDisplayName = payerDisplayName;
        this.originalAmount = originalAmount;
        this.originalCurrencyCode = originalCurrencyCode;
        this.paymentMethodCode = paymentMethodCode;
        this.payerAmount = payerAmount;
        this.payerCurrencyCode = payerCurrencyCode;
        this.exchangeRateToPayerCurrency = exchangeRateToPayerCurrency;
    }

    public long getId() {
        return id;
    }

    public long getTripId() {
        return tripId;
    }

    public long getPayerParticipantId() {
        return payerParticipantId;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public String getDescription() {
        return description;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getPayerDisplayName() {
        return payerDisplayName;
    }

    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public String getOriginalCurrencyCode() {
        return originalCurrencyCode;
    }

    public String getPaymentMethodCode() {
        return paymentMethodCode;
    }

    public BigDecimal getPayerAmount() {
        return payerAmount;
    }

    public String getPayerCurrencyCode() {
        return payerCurrencyCode;
    }

    public BigDecimal getExchangeRateToPayerCurrency() {
        return exchangeRateToPayerCurrency;
    }

    public String getListLabel() {
        return "💶 " + categoryName + ": " + description
                + "\nПлатец: " + payerDisplayName
                + "\nМетод: " + getPaymentMethodLabel()
                + "\nСума: " + originalAmount.toPlainString() + " " + originalCurrencyCode;
    }

    private String getPaymentMethodLabel() {
        if ("CREDIT_CARD".equals(paymentMethodCode)) {
            return "Кредитна карта";
        }
        if ("DEBIT_CARD".equals(paymentMethodCode)) {
            return "Дебитна карта";
        }
        if ("BANK_TRANSFER".equals(paymentMethodCode)) {
            return "Банков превод";
        }
        if ("OTHER".equals(paymentMethodCode)) {
            return "Друго";
        }
        return "В брой";
    }
}
