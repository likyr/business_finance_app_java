package by.bsuir.financeapp.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CurrencyDtos {

    public record CurrencyRatesResponse(
            LocalDate date,
            List<RateEntry> rates
    ) {
    }

    public record RateEntry(
            String currency,
            BigDecimal bynPerUnit
    ) {
    }
}
