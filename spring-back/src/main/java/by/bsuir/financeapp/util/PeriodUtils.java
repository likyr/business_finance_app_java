package by.bsuir.financeapp.util;

import by.bsuir.financeapp.exception.ApiException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class PeriodUtils {

    private PeriodUtils() {
    }

    public static LocalDate[] parsePeriod(String periodType, String period) {
        try {
            return switch (periodType) {
                case "month" -> parseMonth(period);
                case "quarter" -> parseQuarter(period);
                case "year" -> parseYear(period);
                default -> throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Некорректный тип периода: " + periodType + ". Используйте 'month', 'quarter' или 'year'");
            };
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    public static List<String> getMonthsInPeriod(String periodType, String periodValue) {
        LocalDate[] range = parsePeriod(periodType, periodValue);
        List<String> months = new ArrayList<>();
        LocalDate current = LocalDate.of(range[0].getYear(), range[0].getMonth(), 1);
        while (current.isBefore(range[1])) {
            months.add(current.format(DateTimeFormatter.ofPattern("yyyy-MM")));
            current = current.plusMonths(1);
        }
        return months;
    }

    public static String getDateGroupingKey(String periodType, LocalDate date) {
        return switch (periodType) {
            case "month" -> date.toString();
            case "quarter", "year" -> date.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            default -> date.toString();
        };
    }

    private static LocalDate[] parseMonth(String period) {
        String[] parts = period.split("-");
        if (parts.length != 2) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Некорректный формат месяца. Используйте YYYY-MM.");
        }
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        LocalDate start = LocalDate.of(year, month, 1);
        return new LocalDate[]{start, start.plusMonths(1)};
    }

    private static LocalDate[] parseQuarter(String period) {
        String[] parts = period.split("-");
        if (parts.length != 2 || !parts[1].startsWith("Q")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Некорректный формат квартала. Используйте YYYY-QN.");
        }
        int year = Integer.parseInt(parts[0]);
        int quarter = Integer.parseInt(parts[1].substring(1));
        if (quarter < 1 || quarter > 4) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Квартал должен быть от 1 до 4");
        }
        int startMonth = (quarter - 1) * 3 + 1;
        LocalDate start = LocalDate.of(year, startMonth, 1);
        return new LocalDate[]{start, start.plusMonths(3)};
    }

    private static LocalDate[] parseYear(String period) {
        int year = Integer.parseInt(period);
        LocalDate start = LocalDate.of(year, 1, 1);
        return new LocalDate[]{start, start.plusYears(1)};
    }
}

