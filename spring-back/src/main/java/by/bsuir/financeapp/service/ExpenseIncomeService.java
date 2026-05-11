package by.bsuir.financeapp.service;

import by.bsuir.financeapp.entity.AccountEntity;
import by.bsuir.financeapp.entity.CounterpartyEntity;
import by.bsuir.financeapp.entity.ExpenseCategoryEntity;
import by.bsuir.financeapp.entity.ExpenseEntity;
import by.bsuir.financeapp.entity.IncomeEntity;
import by.bsuir.financeapp.exception.ApiException;
import by.bsuir.financeapp.repo.AccountRepository;
import by.bsuir.financeapp.repo.CounterpartyRepository;
import by.bsuir.financeapp.repo.ExpenseCategoryRepository;
import by.bsuir.financeapp.repo.ExpenseRepository;
import by.bsuir.financeapp.repo.IncomeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.ExpenseRequest;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.ExpenseResponse;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.IncomeRequest;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.IncomeResponse;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.SimpleOk;

@Service
public class ExpenseIncomeService {

    private static final Set<String> ALLOWED_CURRENCIES = Set.of("BYN", "USD", "RUB");

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final ExpenseCategoryRepository expenseCategoryRepository;
    private final CounterpartyRepository counterpartyRepository;
    private final AccountRepository accountRepository;
    private final CurrencyConversionService currencyConversion;

    public ExpenseIncomeService(
            ExpenseRepository expenseRepository,
            IncomeRepository incomeRepository,
            ExpenseCategoryRepository expenseCategoryRepository,
            CounterpartyRepository counterpartyRepository,
            AccountRepository accountRepository,
            CurrencyConversionService currencyConversion
    ) {
        this.expenseRepository = expenseRepository;
        this.incomeRepository = incomeRepository;
        this.expenseCategoryRepository = expenseCategoryRepository;
        this.counterpartyRepository = counterpartyRepository;
        this.accountRepository = accountRepository;
        this.currencyConversion = currencyConversion;
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpenses(Integer userId) {
        return expenseRepository.findByUserId(userId).stream().map(this::toExpenseResponse).toList();
    }

    @Transactional
    public ExpenseResponse createExpense(Integer userId, ExpenseRequest request) {
        if (request.categoryId() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Для расхода нужно указать категорию");
        }
        ExpenseCategoryEntity category = findUserCategoryOrThrow(request.categoryId(), userId);

        ExpenseEntity entity = new ExpenseEntity();
        entity.setAmount(request.amount());
        entity.setCurrency(normalizeCurrency(request.currency()));
        entity.setDescription(request.description());
        entity.setDate(request.date());
        entity.setUserId(userId);
        entity.setName(request.name());
        entity.setCategoryId(category.getId());
        entity.setCounterpartyId(resolveCounterpartyId(request.counterpartyId(), userId));
        entity.setAccountId(resolveAccountId(request.accountId(), userId));

        ExpenseEntity saved = expenseRepository.save(entity);
        if (saved.getAccountId() != null) {
            BigDecimal debit = expenseDebitInAccountCurrency(saved);
            adjustAccountBalance(saved.getAccountId(), debit.negate());
        }
        return toExpenseResponse(saved);
    }

    @Transactional
    public ExpenseResponse updateExpense(Integer userId, Integer expenseId, ExpenseRequest request) {
        ExpenseEntity entity = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Расход не найден"));
        if (!userId.equals(entity.getUserId())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Расход не найден");
        }
        Integer oldAccountId = entity.getAccountId();
        BigDecimal oldDebit = expenseDebitInAccountCurrency(entity);

        if (request.amount() != null) entity.setAmount(request.amount());
        if (request.currency() != null) entity.setCurrency(normalizeCurrency(request.currency()));
        if (request.description() != null) entity.setDescription(request.description());
        if (request.date() != null) entity.setDate(request.date());
        if (request.name() != null) entity.setName(request.name());

        if (request.categoryId() != null) {
            ExpenseCategoryEntity category = findUserCategoryOrThrow(request.categoryId(), userId);
            entity.setCategoryId(category.getId());
        }
        if (request.counterpartyId() != null) {
            entity.setCounterpartyId(resolveCounterpartyId(request.counterpartyId(), userId));
        }
        if (request.accountId() != null) {
            entity.setAccountId(resolveAccountId(request.accountId(), userId));
        }
        if (entity.getCategoryId() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Для расхода нужно указать категорию");
        }
        ExpenseEntity saved = expenseRepository.save(entity);
        if (oldAccountId != null) {
            adjustAccountBalance(oldAccountId, oldDebit);
        }
        if (saved.getAccountId() != null) {
            adjustAccountBalance(saved.getAccountId(), expenseDebitInAccountCurrency(saved).negate());
        }
        return toExpenseResponse(saved);
    }

    @Transactional
    public SimpleOk deleteExpense(Integer userId, Integer expenseId) {
        ExpenseEntity entity = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Расход не найден"));
        if (!userId.equals(entity.getUserId())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Расход не найден");
        }
        if (entity.getAccountId() != null) {
            adjustAccountBalance(entity.getAccountId(), expenseDebitInAccountCurrency(entity));
        }
        expenseRepository.delete(entity);
        return new SimpleOk(true);
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> getIncome(Integer userId) {
        return incomeRepository.findByUserId(userId).stream().map(this::toIncomeResponse).toList();
    }

    @Transactional(readOnly = true)
    public byte[] exportExpensesToExcel(Integer userId) {
        List<ExpenseResponse> expenses = getExpenses(userId);
        // Порядок как в таблице на главной: Дата, Название, Сумма, Категория, Описание, Счет, Контрагент
        String[] headers = {"Дата", "Название", "Сумма", "Валюта", "Категория", "Описание", "Счет", "Контрагент"};

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Расходы");
            createHeader(sheet, headers);

            for (int i = 0; i < expenses.size(); i++) {
                ExpenseResponse expense = expenses.get(i);
                Row row = sheet.createRow(i + 1);
                writeCell(row, 0, expense.date() != null ? expense.date().toString() : "");
                writeCell(row, 1, expense.name());
                writeCell(row, 2, formatAmount(expense.amount()));
                writeCell(row, 3, expense.currency() != null ? expense.currency() : "BYN");
                writeCell(row, 4, expense.category());
                writeCell(row, 5, expense.description());
                writeCell(row, 6, expense.account());
                writeCell(row, 7, expense.counterparty());
            }

            autosizeColumns(sheet, headers.length);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Не удалось сформировать Excel с расходами");
        }
    }

    @Transactional(readOnly = true)
    public byte[] exportIncomeToExcel(Integer userId) {
        List<IncomeResponse> incomes = getIncome(userId);
        // Порядок как в таблице на главной: Дата, Название, Сумма, Источник, Описание, Контрагент, Счет
        String[] headers = {"Дата", "Название", "Сумма", "Валюта", "Источник", "Описание", "Контрагент", "Счет"};

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Доходы");
            createHeader(sheet, headers);

            for (int i = 0; i < incomes.size(); i++) {
                IncomeResponse income = incomes.get(i);
                Row row = sheet.createRow(i + 1);
                writeCell(row, 0, income.date() != null ? income.date().toString() : "");
                writeCell(row, 1, income.name());
                writeCell(row, 2, formatAmount(income.amount()));
                writeCell(row, 3, income.currency() != null ? income.currency() : "BYN");
                writeCell(row, 4, income.source());
                writeCell(row, 5, income.description());
                writeCell(row, 6, income.counterparty());
                writeCell(row, 7, income.account());
            }

            autosizeColumns(sheet, headers.length);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Не удалось сформировать Excel с доходами");
        }
    }

    @Transactional
    public IncomeResponse createIncome(Integer userId, IncomeRequest request) {
        IncomeEntity entity = new IncomeEntity();
        entity.setAmount(request.amount());
        entity.setCurrency(normalizeCurrency(request.currency()));
        entity.setSource(request.source());
        entity.setDescription(request.description());
        entity.setDate(request.date());
        entity.setUserId(userId);
        entity.setName(request.name());
        entity.setCounterpartyId(resolveCounterpartyId(request.counterpartyId(), userId));
        entity.setAccountId(resolveAccountId(request.accountId(), userId));

        IncomeEntity saved = incomeRepository.save(entity);
        if (saved.getAccountId() != null) {
            adjustAccountBalance(saved.getAccountId(), incomeCreditInAccountCurrency(saved));
        }
        return toIncomeResponse(saved);
    }

    @Transactional
    public IncomeResponse updateIncome(Integer userId, Integer incomeId, IncomeRequest request) {
        IncomeEntity entity = incomeRepository.findById(incomeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Доход не найден"));
        if (!userId.equals(entity.getUserId())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Доход не найден");
        }
        Integer oldAccountId = entity.getAccountId();
        BigDecimal oldCredit = incomeCreditInAccountCurrency(entity);

        if (request.amount() != null) entity.setAmount(request.amount());
        if (request.currency() != null) entity.setCurrency(normalizeCurrency(request.currency()));
        if (request.source() != null) entity.setSource(request.source());
        if (request.description() != null) entity.setDescription(request.description());
        if (request.date() != null) entity.setDate(request.date());
        if (request.name() != null) entity.setName(request.name());

        if (request.counterpartyId() != null) {
            entity.setCounterpartyId(resolveCounterpartyId(request.counterpartyId(), userId));
        }
        if (request.accountId() != null) {
            entity.setAccountId(resolveAccountId(request.accountId(), userId));
        }

        IncomeEntity saved = incomeRepository.save(entity);
        if (oldAccountId != null) {
            adjustAccountBalance(oldAccountId, oldCredit.negate());
        }
        if (saved.getAccountId() != null) {
            adjustAccountBalance(saved.getAccountId(), incomeCreditInAccountCurrency(saved));
        }
        return toIncomeResponse(saved);
    }

    @Transactional
    public SimpleOk deleteIncome(Integer userId, Integer incomeId) {
        IncomeEntity entity = incomeRepository.findById(incomeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Доход не найден"));
        if (!userId.equals(entity.getUserId())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Доход не найден");
        }
        if (entity.getAccountId() != null) {
            adjustAccountBalance(entity.getAccountId(), incomeCreditInAccountCurrency(entity).negate());
        }
        incomeRepository.delete(entity);
        return new SimpleOk(true);
    }

    private ExpenseResponse toExpenseResponse(ExpenseEntity e) {
        String categoryName = e.getCategory() != null ? e.getCategory().getName() : null;
        String counterpartyName = e.getCounterparty() != null ? e.getCounterparty().getName() : null;
        String accountName = e.getAccount() != null ? e.getAccount().getName() : null;
        return new ExpenseResponse(
                e.getId(), e.getAmount(), e.getCurrency(), categoryName, e.getCategoryId(), e.getCounterpartyId(),
                e.getAccountId(), counterpartyName, accountName, e.getDescription(), e.getDate(), e.getUserId(), e.getName()
        );
    }

    private IncomeResponse toIncomeResponse(IncomeEntity i) {
        String counterpartyName = i.getCounterparty() != null ? i.getCounterparty().getName() : null;
        String accountName = i.getAccount() != null ? i.getAccount().getName() : null;
        return new IncomeResponse(
                i.getId(), i.getAmount(), i.getCurrency(), i.getSource(), i.getCounterpartyId(), i.getAccountId(),
                counterpartyName, accountName, i.getDescription(), i.getDate(), i.getUserId(), i.getName()
        );
    }

    private ExpenseCategoryEntity findUserCategoryOrThrow(Integer categoryId, Integer userId) {
        return expenseCategoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Категория не найдена для пользователя"));
    }

    private Integer resolveCounterpartyId(Integer counterpartyId, Integer userId) {
        if (counterpartyId == null) {
            return null;
        }
        CounterpartyEntity counterparty = counterpartyRepository.findByIdAndUserId(counterpartyId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Контрагент не найден для пользователя"));
        return counterparty.getId();
    }

    private Integer resolveAccountId(Integer accountId, Integer userId) {
        if (accountId == null) {
            return null;
        }
        AccountEntity account = accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Счет не найден для пользователя"));
        return account.getId();
    }

    private String normalizeCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            return "BYN";
        }
        String normalized = currency.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_CURRENCIES.contains(normalized)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Допустимые валюты: BYN, USD, RUB");
        }
        return normalized;
    }

    private BigDecimal expenseDebitInAccountCurrency(ExpenseEntity e) {
        if (e.getAccountId() == null) {
            return null;
        }
        AccountEntity acc = accountRepository.findById(e.getAccountId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Счет не найден"));
        String cur = e.getCurrency() != null ? e.getCurrency() : "BYN";
        return currencyConversion.convert(e.getAmount(), normalizeCurrency(cur), acc.getCurrency(), e.getDate());
    }

    private BigDecimal incomeCreditInAccountCurrency(IncomeEntity e) {
        if (e.getAccountId() == null) {
            return null;
        }
        AccountEntity acc = accountRepository.findById(e.getAccountId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Счет не найден"));
        String cur = e.getCurrency() != null ? e.getCurrency() : "BYN";
        return currencyConversion.convert(e.getAmount(), normalizeCurrency(cur), acc.getCurrency(), e.getDate());
    }

    private void adjustAccountBalance(Integer accountId, BigDecimal delta) {
        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Счет не найден"));
        account.setBalance(account.getBalance().add(delta));
        accountRepository.save(account);
    }

    private void createHeader(Sheet sheet, String[] headers) {
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            writeCell(headerRow, i, headers[i]);
        }
    }

    private void writeCell(Row row, int cellIndex, String value) {
        Cell cell = row.createCell(cellIndex);
        cell.setCellValue(value != null ? value : "");
    }

    private String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        return String.format("%.2f", amount);
    }

    private void autosizeColumns(Sheet sheet, int columnsCount) {
        for (int i = 0; i < columnsCount; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}
