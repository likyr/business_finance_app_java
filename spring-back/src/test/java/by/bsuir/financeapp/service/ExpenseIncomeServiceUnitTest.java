package by.bsuir.financeapp.service;

import by.bsuir.financeapp.dto.ExpenseIncomeDtos;
import by.bsuir.financeapp.entity.AccountEntity;
import by.bsuir.financeapp.entity.AccountType;
import by.bsuir.financeapp.entity.ExpenseCategoryEntity;
import by.bsuir.financeapp.entity.ExpenseEntity;
import by.bsuir.financeapp.exception.ApiException;
import by.bsuir.financeapp.repo.AccountRepository;
import by.bsuir.financeapp.repo.CounterpartyRepository;
import by.bsuir.financeapp.repo.ExpenseCategoryRepository;
import by.bsuir.financeapp.repo.ExpenseRepository;
import by.bsuir.financeapp.repo.IncomeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseIncomeServiceUnitTest {

    @Mock
    private ExpenseRepository expenseRepository;
    @Mock
    private IncomeRepository incomeRepository;
    @Mock
    private ExpenseCategoryRepository expenseCategoryRepository;
    @Mock
    private CounterpartyRepository counterpartyRepository;
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private CurrencyConversionService currencyConversion;

    @InjectMocks
    private ExpenseIncomeService expenseIncomeService;

    @Test
    void createExpenseWithoutCategoryShouldThrowBadRequest() {
        ExpenseIncomeDtos.ExpenseRequest request = new ExpenseIncomeDtos.ExpenseRequest(
                new BigDecimal("100.00"),
                "BYN",
                null,
                null,
                null,
                null,
                "desc",
                LocalDate.now(),
                "Rent"
        );

        assertThatThrownBy(() -> expenseIncomeService.createExpense(1, request))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> {
                    ApiException apiEx = (ApiException) ex;
                    assertThat(apiEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(apiEx.getDetail()).isEqualTo("Для расхода нужно указать категорию");
                });
    }

    @Test
    void createIncomeWithInvalidCurrencyShouldThrowBadRequest() {
        ExpenseIncomeDtos.IncomeRequest request = new ExpenseIncomeDtos.IncomeRequest(
                new BigDecimal("100.00"),
                "EUR",
                "Sale",
                null,
                null,
                "desc",
                LocalDate.now(),
                1,
                "Income name"
        );

        assertThatThrownBy(() -> expenseIncomeService.createIncome(1, request))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> {
                    ApiException apiEx = (ApiException) ex;
                    assertThat(apiEx.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(apiEx.getDetail()).isEqualTo("Допустимые валюты: BYN, USD, RUB");
                });
    }

    @Test
    void createExpenseShouldUpdateAccountBalanceInAccountCurrency() {
        int userId = 1;
        int accountId = 11;
        int categoryId = 22;
        LocalDate date = LocalDate.of(2026, 4, 24);

        ExpenseCategoryEntity category = new ExpenseCategoryEntity();
        category.setId(categoryId);
        category.setUserId(userId);

        AccountEntity account = new AccountEntity();
        account.setId(accountId);
        account.setUserId(userId);
        account.setName("Main account");
        account.setAccountType(AccountType.CASH);
        account.setCurrency("BYN");
        account.setBalance(new BigDecimal("1000.00"));

        when(expenseCategoryRepository.findByIdAndUserId(categoryId, userId)).thenReturn(Optional.of(category));
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(account));
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(currencyConversion.convert(new BigDecimal("50.00"), "USD", "BYN", date))
                .thenReturn(new BigDecimal("160.00"));
        when(expenseRepository.save(any())).thenAnswer(invocation -> {
            var entity = invocation.getArgument(0, by.bsuir.financeapp.entity.ExpenseEntity.class);
            entity.setId(100);
            return entity;
        });

        ExpenseIncomeDtos.ExpenseRequest request = new ExpenseIncomeDtos.ExpenseRequest(
                new BigDecimal("50.00"),
                "USD",
                categoryId,
                null,
                accountId,
                null,
                "Service payment",
                date,
                "Hosting"
        );

        ExpenseIncomeDtos.ExpenseResponse response = expenseIncomeService.createExpense(userId, request);

        assertThat(response.id()).isEqualTo(100);
        assertThat(response.currency()).isEqualTo("USD");
        assertThat(response.accountId()).isEqualTo(accountId);
        assertThat(account.getBalance()).isEqualByComparingTo("840.00");

        ArgumentCaptor<AccountEntity> accountCaptor = ArgumentCaptor.forClass(AccountEntity.class);
        verify(accountRepository).save(accountCaptor.capture());
        assertThat(accountCaptor.getValue().getBalance()).isEqualByComparingTo("840.00");
    }

    @Test
    void updateExpenseShouldRevertOldAndApplyNewAmount() {
        int userId = 1;
        int accountId = 11;
        int categoryId = 22;
        LocalDate oldDate = LocalDate.of(2026, 4, 1);
        LocalDate newDate = LocalDate.of(2026, 4, 2);

        ExpenseCategoryEntity category = new ExpenseCategoryEntity();
        category.setId(categoryId);
        category.setUserId(userId);

        ExpenseEntity existing = new ExpenseEntity();
        existing.setId(5);
        existing.setUserId(userId);
        existing.setAccountId(accountId);
        existing.setCategoryId(categoryId);
        existing.setAmount(new BigDecimal("100.00"));
        existing.setCurrency("USD");
        existing.setDate(oldDate);

        AccountEntity account = new AccountEntity();
        account.setId(accountId);
        account.setUserId(userId);
        account.setName("Main account");
        account.setAccountType(AccountType.CASH);
        account.setCurrency("BYN");
        account.setBalance(new BigDecimal("700.00"));

        when(expenseRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(expenseCategoryRepository.findByIdAndUserId(categoryId, userId)).thenReturn(Optional.of(category));
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(account));
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(currencyConversion.convert(new BigDecimal("100.00"), "USD", "BYN", oldDate))
                .thenReturn(new BigDecimal("300.00"));
        when(currencyConversion.convert(new BigDecimal("50.00"), "USD", "BYN", newDate))
                .thenReturn(new BigDecimal("150.00"));
        when(expenseRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ExpenseIncomeDtos.ExpenseRequest request = new ExpenseIncomeDtos.ExpenseRequest(
                new BigDecimal("50.00"),
                "USD",
                categoryId,
                null,
                accountId,
                null,
                "updated",
                newDate,
                "updated"
        );

        expenseIncomeService.updateExpense(userId, existing.getId(), request);

        assertThat(account.getBalance()).isEqualByComparingTo("850.00");
    }

    @Test
    void deleteExpenseShouldReturnMoneyToAccountAndDeleteEntity() {
        int userId = 1;
        int accountId = 11;
        LocalDate date = LocalDate.of(2026, 4, 24);

        ExpenseEntity existing = new ExpenseEntity();
        existing.setId(10);
        existing.setUserId(userId);
        existing.setAccountId(accountId);
        existing.setAmount(new BigDecimal("20.00"));
        existing.setCurrency("USD");
        existing.setDate(date);

        AccountEntity account = new AccountEntity();
        account.setId(accountId);
        account.setUserId(userId);
        account.setName("Main account");
        account.setAccountType(AccountType.CASH);
        account.setCurrency("BYN");
        account.setBalance(new BigDecimal("100.00"));

        when(expenseRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(currencyConversion.convert(new BigDecimal("20.00"), "USD", "BYN", date))
                .thenReturn(new BigDecimal("60.00"));

        ExpenseIncomeDtos.SimpleOk response = expenseIncomeService.deleteExpense(userId, existing.getId());

        assertThat(response.ok()).isTrue();
        assertThat(account.getBalance()).isEqualByComparingTo("160.00");
        verify(expenseRepository).delete(existing);
    }
}
