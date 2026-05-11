package by.bsuir.financeapp.service;

import by.bsuir.financeapp.dto.NbrbRateJson;
import by.bsuir.financeapp.exception.ApiException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Курсы НБРБ (базовая валюта — BYN): официальный курс за {@code Cur_Scale} единиц иностранной валюты.
 */
@Service
public class NbrbExchangeRateService {

    private static final DateTimeFormatter ON_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    private final RestClient nbrbClient;
    private final ObjectMapper objectMapper;

    private final Map<LocalDate, Cached> cache = new ConcurrentHashMap<>();

    public NbrbExchangeRateService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.nbrbClient = RestClient.builder()
                .baseUrl("https://api.nbrb.by")
                .build();
    }

    /**
     * Сколько BYN стоит 1 единица валюты {@code currency} на дату {@code date}.
     */
    public BigDecimal getBynPerUnit(String currency, LocalDate date) {
        if (currency == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Не указана валюта");
        }
        String c = currency.trim().toUpperCase(Locale.ROOT);
        if ("BYN".equals(c)) {
            return BigDecimal.ONE;
        }
        Map<String, BigDecimal> map = getBynPerUnitMap(date);
        BigDecimal rate = map.get(c);
        if (rate == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Курс НБРБ для валюты " + c + " на дату " + date + " недоступен");
        }
        return rate;
    }

    public Map<String, BigDecimal> getBynPerUnitMap(LocalDate date) {
        LocalDate d = date != null ? date : LocalDate.now();
        Cached cached = cache.get(d);
        long now = System.currentTimeMillis();
        if (cached != null && now - cached.fetchedAtMs < 15 * 60_000L) {
            return cached.bynPerUnit;
        }
        List<NbrbRateJson> list = fetchRates(d);
        Map<String, BigDecimal> map = new ConcurrentHashMap<>();
        map.put("BYN", BigDecimal.ONE);
        for (NbrbRateJson row : list) {
            if (row.abbreviation() == null || row.scale() == null || row.scale() == 0
                    || row.officialRate() == null) {
                continue;
            }
            String abbr = row.abbreviation().trim().toUpperCase(Locale.ROOT);
            BigDecimal perUnit = row.officialRate()
                    .divide(BigDecimal.valueOf(row.scale()), 12, RoundingMode.HALF_UP);
            map.put(abbr, perUnit);
        }
        cache.put(d, new Cached(map, now));
        return map;
    }

    private List<NbrbRateJson> fetchRates(LocalDate onDate) {
        try {
            String json = nbrbClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/exrates/rates")
                            .queryParam("periodicity", 0)
                            .queryParam("ondate", ON_DATE.format(onDate))
                            .build())
                    .retrieve()
                    .body(String.class);
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (RestClientException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Не удалось получить курсы НБРБ: " + e.getMessage());
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Не удалось разобрать ответ НБРБ: " + e.getMessage());
        }
    }

    private record Cached(Map<String, BigDecimal> bynPerUnit, long fetchedAtMs) {
    }
}
