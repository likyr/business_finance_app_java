package by.bsuir.financeapp.api;

import by.bsuir.financeapp.security.CurrentUser;
import by.bsuir.financeapp.service.AccountService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static by.bsuir.financeapp.dto.AccountDtos.AccountRequest;
import static by.bsuir.financeapp.dto.AccountDtos.AccountResponse;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.SimpleOk;

@RestController
public class AccountApi {

    private final AccountService accountService;

    public AccountApi(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/api/accounts")
    public List<AccountResponse> getAccounts() {
        return accountService.getAccounts(CurrentUser.requireUserId());
    }

    @PostMapping("/api/accounts")
    @Transactional
    public AccountResponse createAccount(@RequestBody AccountRequest request) {
        return accountService.createAccount(CurrentUser.requireUserId(), request);
    }

    @PutMapping("/api/accounts/{accountId}")
    @Transactional
    public AccountResponse updateAccount(@PathVariable("accountId") Integer accountId, @RequestBody AccountRequest request) {
        return accountService.updateAccount(CurrentUser.requireUserId(), accountId, request);
    }

    @DeleteMapping("/api/accounts/{accountId}")
    @Transactional
    public SimpleOk deleteAccount(@PathVariable("accountId") Integer accountId) {
        return accountService.deleteAccount(accountId, CurrentUser.requireUserId());
    }
}
