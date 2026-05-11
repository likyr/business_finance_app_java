package by.bsuir.financeapp.service;

import by.bsuir.financeapp.dto.ExpenseIncomeDtos;
import by.bsuir.financeapp.entity.AccountEntity;
import by.bsuir.financeapp.entity.AccountType;
import by.bsuir.financeapp.entity.ExpenseCategoryEntity;
import by.bsuir.financeapp.entity.ExpenseEntity;
import by.bsuir.financeapp.entity.UserEntity;
import by.bsuir.financeapp.repo.AccountRepository;
import by.bsuir.financeapp.repo.ExpenseCategoryRepository;
import by.bsuir.financeapp.repo.ExpenseRepository;
import by.bsuir.financeapp.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@DataJpaTest
@Import(ExpenseIncomeService.class)
class ExpenseIncomeServiceIntegrationTest {

    @Autowired
    private ExpenseIncomeService expenseIncomeService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ExpenseCategoryRepository expenseCategoryRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private ExpenseRepository expenseRepository;

    @MockBean
    private CurrencyConversionService currencyConversionService;

    private Integer userId;
    private Integer categoryId;
    private Integer accountId;

    @BeforeEach
    void setUp() {
        UserEntity user = new UserEntity();
        user.setEmail("integration@test.local");
        user.setPassword("password");
        user.setRole("USER");
        user = userRepository.save(user);
        userId = user.getId();

        ExpenseCategoryEntity category = new ExpenseCategoryEntity();
        category.setName("Services");
        category.setUserId(userId);
        category = expenseCategoryRepository.save(category);
        categoryId = category.getId();

        AccountEntity account = new AccountEntity();
        account.setUserId(userId);
        account.setName("Primary");
        account.setAccountType(AccountType.CASH);
        account.setCurrency("BYN");
        account.setBalance(new BigDecimal("1000.00"));
        account = accountRepository.save(account);
        accountId = account.getId();
    }

    @Test
    void createExpenseShouldPersistExpenseAndDecreaseBalance() {
        LocalDate date = LocalDate.of(2026, 4, 24);
        when(currencyConversionService.convert(eq(new BigDecimal("100.00")), eq("USD"), eq("BYN"), eq(date)))
                .thenReturn(new BigDecimal("300.00"));

        ExpenseIncomeDtos.ExpenseRequest request = new ExpenseIncomeDtos.ExpenseRequest(
                new BigDecimal("100.00"),
                "USD",
                categoryId,
                null,
                accountId,
                null,
                "Cloud payment",
                date,
                "Infrastructure"
        );

        ExpenseIncomeDtos.ExpenseResponse response = expenseIncomeService.createExpense(userId, request);

        assertThat(response.id()).isNotNull();
        assertThat(response.amount()).isEqualByComparingTo("100.00");
        assertThat(response.currency()).isEqualTo("USD");
        assertThat(response.accountId()).isEqualTo(accountId);

        AccountEntity updatedAccount = accountRepository.findById(accountId).orElseThrow();
        assertThat(updatedAccount.getBalance()).isEqualByComparingTo("700.00");

        List<ExpenseEntity> expenses = expenseRepository.findByUserId(userId);
        assertThat(expenses).hasSize(1);
        assertThat(expenses.get(0).getDescription()).isEqualTo("Cloud payment");
    }

    @Test
    void updateExpenseShouldRecalculateBalanceUsingOldAndNewAmounts() {
        LocalDate oldDate = LocalDate.of(2026, 4, 1);
        LocalDate newDate = LocalDate.of(2026, 4, 15);

        when(currencyConversionService.convert(eq(new BigDecimal("100.00")), eq("USD"), eq("BYN"), eq(oldDate)))
                .thenReturn(new BigDecimal("300.00"));
        when(currencyConversionService.convert(eq(new BigDecimal("50.00")), eq("USD"), eq("BYN"), eq(newDate)))
                .thenReturn(new BigDecimal("150.00"));
        when(currencyConversionService.convert(any(), eq("BYN"), eq("BYN"), any()))
                .thenAnswer(invocation -> invocation.getArgument(0, BigDecimal.class));

        ExpenseIncomeDtos.ExpenseRequest createRequest = new ExpenseIncomeDtos.ExpenseRequest(
                new BigDecimal("100.00"),
                "USD",
                categoryId,
                null,
                accountId,
                null,
                "First",
                oldDate,
                "Expense 1"
        );
        ExpenseIncomeDtos.ExpenseResponse created = expenseIncomeService.createExpense(userId, createRequest);
        assertThat(accountRepository.findById(accountId).orElseThrow().getBalance()).isEqualByComparingTo("700.00");

        ExpenseIncomeDtos.ExpenseRequest updateRequest = new ExpenseIncomeDtos.ExpenseRequest(
                new BigDecimal("50.00"),
                "USD",
                categoryId,
                null,
                accountId,
                null,
                "Updated",
                newDate,
                "Expense 1"
        );
        expenseIncomeService.updateExpense(userId, created.id(), updateRequest);

        AccountEntity accountAfterUpdate = accountRepository.findById(accountId).orElseThrow();
        assertThat(accountAfterUpdate.getBalance()).isEqualByComparingTo("850.00");
    }
}
