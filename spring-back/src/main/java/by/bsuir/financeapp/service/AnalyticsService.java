package by.bsuir.financeapp.service;

import by.bsuir.financeapp.entity.ExpenseEntity;
import by.bsuir.financeapp.entity.IncomeEntity;
import by.bsuir.financeapp.repo.ExpenseRepository;
import by.bsuir.financeapp.repo.IncomeRepository;
import by.bsuir.financeapp.util.PeriodUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static by.bsuir.financeapp.dto.AnalyticsDtos.ExpenseCategoryItem;
import static by.bsuir.financeapp.dto.AnalyticsDtos.IncomeExpenseItem;
import static by.bsuir.financeapp.dto.AnalyticsDtos.ProfitByMonthItem;
import static by.bsuir.financeapp.dto.AnalyticsDtos.ProfitResponse;

@Service
public class AnalyticsService {

    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;
    private final CurrencyConversionService currencyConversion;

    public AnalyticsService(
            IncomeRepository incomeRepository,
            ExpenseRepository expenseRepository,
            CurrencyConversionService currencyConversion
    ) {
        this.incomeRepository = incomeRepository;
        this.expenseRepository = expenseRepository;
        this.currencyConversion = currencyConversion;
    }

    public ProfitResponse getProfit(Integer userId, String period, String periodValue) {
        LocalDate[] range = PeriodUtils.parsePeriod(period, periodValue);
        BigDecimal totalIncome = getIncomes(userId, range[0], range[1]).stream()
                .map(i -> currencyConversion.convertToByn(i.getAmount(), i.getCurrency(), i.getDate()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalExpense = getExpenses(userId, range[0], range[1]).stream()
                .map(e -> currencyConversion.convertToByn(e.getAmount(), e.getCurrency(), e.getDate()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal netProfit = totalIncome.subtract(totalExpense);
        BigDecimal profitability = totalIncome.compareTo(BigDecimal.ZERO) > 0
                ? netProfit.multiply(BigDecimal.valueOf(100)).divide(totalIncome, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        return new ProfitResponse(netProfit, profitability);
    }

    public List<IncomeExpenseItem> getIncomeExpense(Integer userId, String period, String periodValue) {
        LocalDate[] range = PeriodUtils.parsePeriod(period, periodValue);
        Map<String, BigDecimal> incomeByDate = new HashMap<>();
        Map<String, BigDecimal> expenseByDate = new HashMap<>();

        for (IncomeEntity income : getIncomes(userId, range[0], range[1])) {
            String key = PeriodUtils.getDateGroupingKey(period, income.getDate());
            incomeByDate.merge(key, currencyConversion.convertToByn(income.getAmount(), income.getCurrency(), income.getDate()), BigDecimal::add);
        }
        for (ExpenseEntity expense : getExpenses(userId, range[0], range[1])) {
            String key = PeriodUtils.getDateGroupingKey(period, expense.getDate());
            expenseByDate.merge(key, currencyConversion.convertToByn(expense.getAmount(), expense.getCurrency(), expense.getDate()), BigDecimal::add);
        }

        Set<String> allDates = new TreeSet<>();
        allDates.addAll(incomeByDate.keySet());
        allDates.addAll(expenseByDate.keySet());

        return allDates.stream()
                .map(date -> new IncomeExpenseItem(date, incomeByDate.getOrDefault(date, BigDecimal.ZERO), expenseByDate.getOrDefault(date, BigDecimal.ZERO)))
                .toList();
    }

    public List<ExpenseCategoryItem> getExpenseCategories(Integer userId, String period, String periodValue) {
        LocalDate[] range = PeriodUtils.parsePeriod(period, periodValue);
        Map<String, BigDecimal> totals = new HashMap<>();
        for (ExpenseEntity expense : getExpenses(userId, range[0], range[1])) {
            String categoryName = getCategoryName(expense);
            if (categoryName != null) {
                totals.merge(categoryName, currencyConversion.convertToByn(expense.getAmount(), expense.getCurrency(), expense.getDate()), BigDecimal::add);
            }
        }
        return totals.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new ExpenseCategoryItem(entry.getKey(), entry.getValue()))
                .toList();
    }

    public List<ProfitByMonthItem> getProfitByMonths(Integer userId, String period, String periodValue) {
        LocalDate[] range = PeriodUtils.parsePeriod(period, periodValue);
        List<ProfitByMonthItem> result = new ArrayList<>();

        if ("month".equals(period)) {
            LocalDate current = range[0];
            while (current.isBefore(range[1])) {
                BigDecimal totalIncome = getIncomes(userId, current, current.plusDays(1)).stream()
                        .map(i -> currencyConversion.convertToByn(i.getAmount(), i.getCurrency(), i.getDate()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal totalExpense = getExpenses(userId, current, current.plusDays(1)).stream()
                        .map(e -> currencyConversion.convertToByn(e.getAmount(), e.getCurrency(), e.getDate()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                result.add(new ProfitByMonthItem(current.toString(), totalIncome.subtract(totalExpense)));
                current = current.plusDays(1);
            }
            return result;
        }

        for (String month : PeriodUtils.getMonthsInPeriod(period, periodValue)) {
            LocalDate[] monthRange = PeriodUtils.parsePeriod("month", month);
            BigDecimal totalIncome = getIncomes(userId, monthRange[0], monthRange[1]).stream()
                    .map(i -> currencyConversion.convertToByn(i.getAmount(), i.getCurrency(), i.getDate()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalExpense = getExpenses(userId, monthRange[0], monthRange[1]).stream()
                    .map(e -> currencyConversion.convertToByn(e.getAmount(), e.getCurrency(), e.getDate()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            result.add(new ProfitByMonthItem(month, totalIncome.subtract(totalExpense)));
        }
        return result;
    }

    public List<Map<String, Object>> getExpensesByCategories(Integer userId, String period, String periodValue) {
        LocalDate[] range = PeriodUtils.parsePeriod(period, periodValue);
        Map<String, Map<String, BigDecimal>> grouped = new TreeMap<>();
        Set<String> categories = new TreeSet<>();

        for (ExpenseEntity expense : getExpenses(userId, range[0], range[1])) {
            String dateKey = PeriodUtils.getDateGroupingKey(period, expense.getDate());
            String expenseType = getCategoryName(expense);
            if (expenseType == null) {
                continue;
            }
            categories.add(expenseType);
            grouped.computeIfAbsent(dateKey, ignored -> new HashMap<>()).merge(
                    expenseType,
                    currencyConversion.convertToByn(expense.getAmount(), expense.getCurrency(), expense.getDate()),
                    BigDecimal::add);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Map<String, BigDecimal>> entry : grouped.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", entry.getKey());
            for (String type : categories) {
                item.put(type, entry.getValue().getOrDefault(type, BigDecimal.ZERO));
            }
            result.add(item);
        }
        return result;
    }

    private List<IncomeEntity> getIncomes(Integer userId, LocalDate start, LocalDate end) {
        return incomeRepository.findByUserIdAndDateGreaterThanEqualAndDateLessThan(userId, start, end);
    }

    private List<ExpenseEntity> getExpenses(Integer userId, LocalDate start, LocalDate end) {
        return expenseRepository.findByUserIdAndDateGreaterThanEqualAndDateLessThan(userId, start, end);
    }

    private String getCategoryName(ExpenseEntity expense) {
        return expense.getCategory() != null ? expense.getCategory().getName() : null;
    }
}
