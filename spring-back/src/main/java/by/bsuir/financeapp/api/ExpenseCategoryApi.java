package by.bsuir.financeapp.api;

import by.bsuir.financeapp.security.CurrentUser;
import by.bsuir.financeapp.service.ExpenseCategoryService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.ExpenseCategoryRequest;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.ExpenseCategoryResponse;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.SimpleOk;

@RestController
public class ExpenseCategoryApi {

    private final ExpenseCategoryService expenseCategoryService;

    public ExpenseCategoryApi(ExpenseCategoryService expenseCategoryService) {
        this.expenseCategoryService = expenseCategoryService;
    }

    @GetMapping("/api/expense-categories")
    public List<ExpenseCategoryResponse> getCategories() {
        return expenseCategoryService.getCategories(CurrentUser.requireUserId());
    }

    @PostMapping("/api/expense-categories")
    @Transactional
    public ExpenseCategoryResponse createCategory(@RequestBody ExpenseCategoryRequest request) {
        return expenseCategoryService.createCategory(CurrentUser.requireUserId(), request);
    }

    @PutMapping("/api/expense-categories/{categoryId}")
    @Transactional
    public ExpenseCategoryResponse updateCategory(
            @PathVariable("categoryId") Integer categoryId,
            @RequestBody ExpenseCategoryRequest request
    ) {
        return expenseCategoryService.updateCategory(CurrentUser.requireUserId(), categoryId, request);
    }

    @DeleteMapping("/api/expense-categories/{categoryId}")
    @Transactional
    public SimpleOk deleteCategory(@PathVariable("categoryId") Integer categoryId) {
        return expenseCategoryService.deleteCategory(categoryId, CurrentUser.requireUserId());
    }
}
