package by.bsuir.financeapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public class CompanyDtos {

    public record CompanyUpdateRequest(
            @JsonProperty("tax_system")
            String taxSystem,
            @JsonProperty("company_name")
            String companyName,
            @Pattern(regexp = "^[0-9]{9}$", message = "УНП должен содержать 9 цифр")
            String unp,
            String region,
            @JsonProperty("activity_type")
            String activityType
    ) {
    }

    public record CompanyResponse(
            @JsonProperty("tax_system")
            String taxSystem,
            @JsonProperty("company_name")
            String companyName,
            String unp,
            String region,
            @JsonProperty("activity_type")
            String activityType
    ) {
    }

    public record OptionItem(
            Integer id,
            String name,
            String value
    ) {
    }

    public record ErrorDetail(
            List<String> loc,
            String msg,
            String type
    ) {
    }
}

