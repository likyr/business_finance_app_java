package by.bsuir.financeapp.service;

import by.bsuir.financeapp.entity.ExpenseCategoryEntity;
import by.bsuir.financeapp.exception.ApiException;
import by.bsuir.financeapp.repo.ExpenseCategoryRepository;
import by.bsuir.financeapp.repo.ExpenseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.ExpenseCategoryRequest;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.ExpenseCategoryResponse;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.SimpleOk;

@Service
public class ExpenseCategoryService {

    private final ExpenseCategoryRepository expenseCategoryRepository;
    private final ExpenseRepository expenseRepository;

    public ExpenseCategoryService(ExpenseCategoryRepository expenseCategoryRepository, ExpenseRepository expenseRepository) {
        this.expenseCategoryRepository = expenseCategoryRepository;
        this.expenseRepository = expenseRepository;
    }

    public List<ExpenseCategoryResponse> getCategories(Integer userId) {
        return expenseCategoryRepository.findByUserIdOrderByNameAsc(userId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public ExpenseCategoryResponse createCategory(Integer userId, ExpenseCategoryRequest request) {
        String normalizedName = validateAndNormalizeName(request.name());
        if (expenseCategoryRepository.existsByUserIdAndNameIgnoreCase(userId, normalizedName)) {
            throw new ApiException(HttpStatus.CONFLICT, "Категория с таким именем уже существует");
        }

        ExpenseCategoryEntity entity = new ExpenseCategoryEntity();
        entity.setName(normalizedName);
        entity.setUserId(userId);
        return toResponse(expenseCategoryRepository.save(entity));
    }

    @Transactional
    public ExpenseCategoryResponse updateCategory(Integer userId, Integer categoryId, ExpenseCategoryRequest request) {
        String normalizedName = validateAndNormalizeName(request.name());

        ExpenseCategoryEntity entity = expenseCategoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Категория не найдена"));

        if (expenseCategoryRepository.existsByUserIdAndNameIgnoreCaseAndIdNot(userId, normalizedName, categoryId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Категория с таким именем уже существует");
        }

        entity.setName(normalizedName);
        return toResponse(expenseCategoryRepository.save(entity));
    }

    @Transactional
    public SimpleOk deleteCategory(Integer categoryId, Integer userId) {
        ExpenseCategoryEntity entity = expenseCategoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Категория не найдена"));
        if (expenseRepository.existsByCategoryId(categoryId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Нельзя удалить категорию, которая используется в расходах");
        }
        expenseCategoryRepository.delete(entity);
        return new SimpleOk(true);
    }

    private ExpenseCategoryResponse toResponse(ExpenseCategoryEntity entity) {
        return new ExpenseCategoryResponse(entity.getId(), entity.getName(), entity.getUserId());
    }

    private String validateAndNormalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Имя категории не может быть пустым");
        }
        return name.trim();
    }
}
