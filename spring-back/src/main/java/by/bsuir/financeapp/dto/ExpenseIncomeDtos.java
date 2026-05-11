package by.bsuir.financeapp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseIncomeDtos {

    public record ExpenseRequest(
            BigDecimal amount,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String currency,
            @JsonProperty("category_id")
            Integer categoryId,
            @JsonProperty("counterparty_id")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            Integer counterpartyId,
            @JsonProperty("account_id")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            Integer accountId,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String category,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String description,
            LocalDate date,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String name
    ) {
    }

    public record ExpenseResponse(
            Integer id,
            BigDecimal amount,
            String currency,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String category,
            @JsonProperty("category_id")
            Integer categoryId,
            @JsonProperty("counterparty_id")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            Integer counterpartyId,
            @JsonProperty("account_id")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            Integer accountId,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String counterparty,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String account,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String description,
            LocalDate date,
            @JsonProperty("user_id")
            Integer userId,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String name
    ) {
    }

    public record IncomeRequest(
            BigDecimal amount,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String currency,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String source,
            @JsonProperty("counterparty_id")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            Integer counterpartyId,
            @JsonProperty("account_id")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            Integer accountId,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String description,
            LocalDate date,
            @JsonProperty("user_id")
            Integer userId,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String name
    ) {
    }

    public record IncomeResponse(
            Integer id,
            BigDecimal amount,
            String currency,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String source,
            @JsonProperty("counterparty_id")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            Integer counterpartyId,
            @JsonProperty("account_id")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            Integer accountId,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String counterparty,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String account,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String description,
            LocalDate date,
            @JsonProperty("user_id")
            Integer userId,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String name
    ) {
    }

    public record ExpenseCategoryRequest(
            String name,
            @JsonProperty("user_id")
            Integer userId
    ) {
    }

    public record ExpenseCategoryResponse(
            Integer id,
            String name,
            @JsonProperty("user_id")
            Integer userId
    ) {
    }

    public record CounterpartyRequest(
            String name,
            String unp,
            @JsonProperty("legal_form")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String legalForm,
            @JsonProperty("legal_adress")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String legalAdress,
            @JsonProperty("contact_person")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String contactPerson,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String phone,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String email,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String notes,
            @JsonProperty("is_active")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            Boolean isActive
    ) {
    }

    public record CounterpartyResponse(
            Integer id,
            String name,
            String unp,
            @JsonProperty("legal_form")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String legalForm,
            @JsonProperty("legal_adress")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String legalAdress,
            @JsonProperty("contact_person")
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String contactPerson,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String phone,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String email,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            String notes,
            @JsonProperty("is_active")
            Boolean isActive,
            @JsonProperty("user_id")
            Integer userId
    ) {
    }

    public record SimpleOk(boolean ok) {
    }
}

