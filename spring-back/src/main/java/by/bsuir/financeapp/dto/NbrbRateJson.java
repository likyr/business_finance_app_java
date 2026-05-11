package by.bsuir.financeapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record NbrbRateJson(
        @JsonProperty("Cur_Abbreviation")
        String abbreviation,
        @JsonProperty("Cur_Scale")
        Integer scale,
        @JsonProperty("Cur_OfficialRate")
        BigDecimal officialRate
) {
}
