package by.bsuir.financeapp.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class AnalyticsDtos {

    public record ProfitResponse(
            @JsonProperty("profit")
            BigDecimal netProfit,
            @JsonProperty("profitability_percent")
            BigDecimal profitabilityPercent
    ) {
    }

    public record IncomeExpenseItem(
            String date,
            @JsonProperty("income_amount")
            BigDecimal incomeAmount,
            @JsonProperty("expense_amount")
            BigDecimal expenseAmount
    ) {
    }

    public record ExpenseCategoryItem(
            String name,
            BigDecimal value
    ) {
    }

    public record ProfitByMonthItem(
            String month,
            @JsonProperty("net_profit")
            BigDecimal netProfit
    ) {
    }

    public static class ExpensesByCategoriesItem {

        private String date;

        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        private Map<String, BigDecimal> values = new HashMap<>();

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        @JsonAnySetter
        public void add(String key, BigDecimal value) {
            if ("date".equals(key)) {
                this.date = value != null ? value.toPlainString() : null;
            } else {
                values.put(key, value);
            }
        }

        public Map<String, BigDecimal> getValues() {
            return values;
        }
    }
}

