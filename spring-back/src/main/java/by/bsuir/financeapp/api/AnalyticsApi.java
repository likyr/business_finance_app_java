package by.bsuir.financeapp.api;

import by.bsuir.financeapp.security.CurrentUser;
import by.bsuir.financeapp.service.AnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import static by.bsuir.financeapp.dto.AnalyticsDtos.ExpenseCategoryItem;
import static by.bsuir.financeapp.dto.AnalyticsDtos.IncomeExpenseItem;
import static by.bsuir.financeapp.dto.AnalyticsDtos.ProfitByMonthItem;
import static by.bsuir.financeapp.dto.AnalyticsDtos.ProfitResponse;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsApi {

    private final AnalyticsService analyticsService;

    public AnalyticsApi(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/profit")
    public ProfitResponse getProfit(
            @RequestParam("period") String period,
            @RequestParam("period_value") String periodValue
    ) {
        return analyticsService.getProfit(CurrentUser.requireUserId(), period, periodValue);
    }

    @GetMapping("/income-expense")
    public List<IncomeExpenseItem> getIncomeExpense(
            @RequestParam("period") String period,
            @RequestParam("period_value") String periodValue
    ) {
        return analyticsService.getIncomeExpense(CurrentUser.requireUserId(), period, periodValue);
    }

    @GetMapping("/expense-categories")
    public List<ExpenseCategoryItem> getExpenseCategories(
            @RequestParam("period") String period,
            @RequestParam("period_value") String periodValue
    ) {
        return analyticsService.getExpenseCategories(CurrentUser.requireUserId(), period, periodValue);
    }

    @GetMapping("/profit-by-months")
    public List<ProfitByMonthItem> getProfitByMonths(
            @RequestParam("period") String period,
            @RequestParam("period_value") String periodValue
    ) {
        return analyticsService.getProfitByMonths(CurrentUser.requireUserId(), period, periodValue);
    }

    @GetMapping("/expenses-by-categories")
    public List<Map<String, Object>> getExpensesByCategories(
            @RequestParam("period") String period,
            @RequestParam("period_value") String periodValue
    ) {
        return analyticsService.getExpensesByCategories(CurrentUser.requireUserId(), period, periodValue);
    }
}
