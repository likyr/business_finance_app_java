package by.bsuir.financeapp.api;

import by.bsuir.financeapp.dto.CurrencyDtos.CurrencyRatesResponse;
import by.bsuir.financeapp.dto.CurrencyDtos.RateEntry;
import by.bsuir.financeapp.service.NbrbExchangeRateService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@RestController
public class CurrencyApi {

    private final NbrbExchangeRateService nbrbExchangeRateService;

    public CurrencyApi(NbrbExchangeRateService nbrbExchangeRateService) {
        this.nbrbExchangeRateService = nbrbExchangeRateService;
    }

    @GetMapping("/api/currency/rates")
    public CurrencyRatesResponse getRates(
            @RequestParam(name = "date", required = false) LocalDate date) {
        LocalDate d = date != null ? date : LocalDate.now();
        Map<String, BigDecimal> map = nbrbExchangeRateService.getBynPerUnitMap(d);
        List<RateEntry> rates = map.entrySet().stream()
                .sorted(Comparator.comparing(Map.Entry::getKey))
                .map(e -> new RateEntry(e.getKey(), e.getValue()))
                .toList();
        return new CurrencyRatesResponse(d, rates);
    }
}
