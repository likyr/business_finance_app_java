package by.bsuir.financeapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

public class TaxDtos {

    public record TaxResponse(
            Integer id,
            @JsonProperty("tax_name")
            String taxName,
            BigDecimal amount
    ) {
    }

    public record TaxReportRequest(
            String period
    ) {
    }

    public record IncomeTaxTypeResponse(
            String name,
            BigDecimal value
    ) {
    }

    public record IncomeTaxTypeUpdate(
            String name,
            BigDecimal value
    ) {
    }

    public record UpdateIncomeTaxTypesResponse(
            boolean success,
            String message
    ) {
    }

    public record UnifiedTaxRateResponse(
            String region,
            @JsonProperty("activity_type")
            String activityType,
            BigDecimal rate
    ) {
    }

    public record UnifiedTaxRateUpdate(
            String region,
            @JsonProperty("activity_type")
            String activityType,
            BigDecimal rate
    ) {
    }

    public record UpdateUnifiedTaxRateResponse(
            boolean success,
            String message,
            String region,
            @JsonProperty("activity_type")
            String activityType,
            BigDecimal rate
    ) {
    }

    public record UpdateIncomeTaxTypesRequest(
            List<IncomeTaxTypeUpdate> items
    ) {
    }
}

