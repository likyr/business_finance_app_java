package by.bsuir.financeapp.dto;

import by.bsuir.financeapp.entity.AccountType;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public class AccountDtos {

    public record AccountRequest(
            String name,
            @JsonProperty("account_type")
            AccountType accountType,
            String currency,
            BigDecimal balance
    ) {
    }

    public record AccountResponse(
            Integer id,
            @JsonProperty("user_id")
            Integer userId,
            String name,
            @JsonProperty("account_type")
            AccountType accountType,
            String currency,
            BigDecimal balance
    ) {
    }
}
