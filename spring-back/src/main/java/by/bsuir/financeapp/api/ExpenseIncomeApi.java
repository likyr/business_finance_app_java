package by.bsuir.financeapp.api;

import by.bsuir.financeapp.security.CurrentUser;
import by.bsuir.financeapp.service.ExpenseIncomeService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.ExpenseRequest;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.ExpenseResponse;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.IncomeRequest;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.IncomeResponse;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.SimpleOk;

@RestController
public class ExpenseIncomeApi {

    private final ExpenseIncomeService expenseIncomeService;

    public ExpenseIncomeApi(ExpenseIncomeService expenseIncomeService) {
        this.expenseIncomeService = expenseIncomeService;
    }

    @GetMapping("/api/expenses")
    public List<ExpenseResponse> getExpenses() {
        return expenseIncomeService.getExpenses(CurrentUser.requireUserId());
    }

    @GetMapping("/api/expenses/export")
    public ResponseEntity<byte[]> exportExpenses() {
        byte[] file = expenseIncomeService.exportExpensesToExcel(CurrentUser.requireUserId());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=expenses.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(file);
    }

    @PostMapping("/api/expenses")
    @Transactional
    public ExpenseResponse createExpense(@RequestBody ExpenseRequest request) {
        return expenseIncomeService.createExpense(CurrentUser.requireUserId(), request);
    }

    @PutMapping("/api/expenses/{expenseId}")
    @Transactional
    public ExpenseResponse updateExpense(@PathVariable("expenseId") Integer expenseId, @RequestBody ExpenseRequest request) {
        return expenseIncomeService.updateExpense(CurrentUser.requireUserId(), expenseId, request);
    }

    @DeleteMapping("/api/expenses/{expenseId}")
    @Transactional
    public SimpleOk deleteExpense(@PathVariable("expenseId") Integer expenseId) {
        return expenseIncomeService.deleteExpense(CurrentUser.requireUserId(), expenseId);
    }

    @GetMapping("/api/income")
    public List<IncomeResponse> getIncome() {
        return expenseIncomeService.getIncome(CurrentUser.requireUserId());
    }

    @GetMapping("/api/income/export")
    public ResponseEntity<byte[]> exportIncome() {
        byte[] file = expenseIncomeService.exportIncomeToExcel(CurrentUser.requireUserId());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=income.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(file);
    }

    @PostMapping("/api/income")
    @Transactional
    public IncomeResponse createIncome(@RequestBody IncomeRequest request) {
        return expenseIncomeService.createIncome(CurrentUser.requireUserId(), request);
    }

    @PutMapping("/api/income/{incomeId}")
    @Transactional
    public IncomeResponse updateIncome(@PathVariable("incomeId") Integer incomeId, @RequestBody IncomeRequest request) {
        return expenseIncomeService.updateIncome(CurrentUser.requireUserId(), incomeId, request);
    }

    @DeleteMapping("/api/income/{incomeId}")
    @Transactional
    public SimpleOk deleteIncome(@PathVariable("incomeId") Integer incomeId) {
        return expenseIncomeService.deleteIncome(CurrentUser.requireUserId(), incomeId);
    }
}
