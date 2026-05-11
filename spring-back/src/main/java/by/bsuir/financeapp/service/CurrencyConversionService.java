package by.bsuir.financeapp.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Locale;

@Service
public class CurrencyConversionService {

    private final NbrbExchangeRateService nbrbExchangeRateService;

    public CurrencyConversionService(NbrbExchangeRateService nbrbExchangeRateService) {
        this.nbrbExchangeRateService = nbrbExchangeRateService;
    }

    public BigDecimal convert(BigDecimal amount, String fromCurrency, String toCurrency, LocalDate date) {
        if (amount == null) {
            return null;
        }
        String from = normalize(fromCurrency);
        String to = normalize(toCurrency);
        if (from.equals(to)) {
            return amount;
        }
        BigDecimal bynPerFrom = nbrbExchangeRateService.getBynPerUnit(from, date);
        BigDecimal bynPerTo = nbrbExchangeRateService.getBynPerUnit(to, date);
        BigDecimal inByn = amount.multiply(bynPerFrom);
        return inByn.divide(bynPerTo, 2, RoundingMode.HALF_UP);
    }

    /** Сумма в белорусских рублях по курсу НБРБ на дату операции. */
    public BigDecimal convertToByn(BigDecimal amount, String currency, LocalDate date) {
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        return convert(amount, normalize(currency), "BYN", date);
    }

    private String normalize(String currency) {
        if (currency == null || currency.isBlank()) {
            return "BYN";
        }
        return currency.trim().toUpperCase(Locale.ROOT);
    }
}
