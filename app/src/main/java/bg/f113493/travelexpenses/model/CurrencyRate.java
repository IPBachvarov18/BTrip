package bg.f113493.travelexpenses.model;

import java.math.BigDecimal;

/**
 * Stores an exchange rate downloaded from the remote currency API.
 */
public class CurrencyRate {
    private final String baseCurrencyCode;
    private final String targetCurrencyCode;
    private final BigDecimal exchangeRate;
    private final long fetchedAt;

    public CurrencyRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal exchangeRate, long fetchedAt) {
        this.baseCurrencyCode = baseCurrencyCode;
        this.targetCurrencyCode = targetCurrencyCode;
        this.exchangeRate = exchangeRate;
        this.fetchedAt = fetchedAt;
    }

    public String getBaseCurrencyCode() {
        return baseCurrencyCode;
    }

    public String getTargetCurrencyCode() {
        return targetCurrencyCode;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public long getFetchedAt() {
        return fetchedAt;
    }
}
