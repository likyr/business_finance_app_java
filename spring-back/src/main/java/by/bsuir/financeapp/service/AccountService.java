package by.bsuir.financeapp.service;

import by.bsuir.financeapp.entity.AccountEntity;
import by.bsuir.financeapp.exception.ApiException;
import by.bsuir.financeapp.repo.AccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import static by.bsuir.financeapp.dto.AccountDtos.AccountRequest;
import static by.bsuir.financeapp.dto.AccountDtos.AccountResponse;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.SimpleOk;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAccounts(Integer userId) {
        return accountRepository.findByUserIdOrderByIdAsc(userId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public AccountResponse createAccount(Integer userId, AccountRequest request) {
        String normalizedName = validateAndNormalizeName(request.name());
        String normalizedCurrency = validateAndNormalizeCurrency(request.currency());
        validateAccountType(request.accountType());

        if (accountRepository.existsByUserIdAndNameIgnoreCase(userId, normalizedName)) {
            throw new ApiException(HttpStatus.CONFLICT, "Счет с таким именем уже существует");
        }

        AccountEntity entity = new AccountEntity();
        entity.setUserId(userId);
        entity.setName(normalizedName);
        entity.setAccountType(request.accountType());
        entity.setCurrency(normalizedCurrency);
        entity.setBalance(request.balance() != null ? request.balance() : BigDecimal.ZERO);
        return toResponse(accountRepository.save(entity));
    }

    @Transactional
    public AccountResponse updateAccount(Integer userId, Integer accountId, AccountRequest request) {
        String normalizedName = validateAndNormalizeName(request.name());
        String normalizedCurrency = validateAndNormalizeCurrency(request.currency());
        validateAccountType(request.accountType());
        validateBalance(request.balance());

        AccountEntity entity = accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Счет не найден"));

        if (accountRepository.existsByUserIdAndNameIgnoreCaseAndIdNot(userId, normalizedName, accountId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Счет с таким именем уже существует");
        }

        entity.setName(normalizedName);
        entity.setAccountType(request.accountType());
        entity.setCurrency(normalizedCurrency);
        entity.setBalance(request.balance());
        return toResponse(accountRepository.save(entity));
    }

    @Transactional
    public SimpleOk deleteAccount(Integer accountId, Integer userId) {
        AccountEntity entity = accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Счет не найден"));
        accountRepository.delete(entity);
        return new SimpleOk(true);
    }

    private AccountResponse toResponse(AccountEntity entity) {
        return new AccountResponse(
                entity.getId(),
                entity.getUserId(),
                entity.getName(),
                entity.getAccountType(),
                entity.getCurrency(),
                entity.getBalance()
        );
    }

    private String validateAndNormalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Название счета не может быть пустым");
        }
        return name.trim();
    }

    private void validateAccountType(Enum<?> accountType) {
        if (accountType == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Не указан тип счета");
        }
    }

    private String validateAndNormalizeCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Не указана валюта счета");
        }
        String normalized = currency.trim().toUpperCase(Locale.ROOT);
        if (!normalized.matches("^[A-Z]{3}$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Валюта должна быть в формате ISO-4217 (3 символа)");
        }
        return normalized;
    }

    private void validateBalance(BigDecimal balance) {
        if (balance == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Не указан баланс счета");
        }
    }
}
