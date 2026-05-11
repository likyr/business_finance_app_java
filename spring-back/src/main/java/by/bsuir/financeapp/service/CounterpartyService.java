package by.bsuir.financeapp.service;

import by.bsuir.financeapp.entity.CounterpartyEntity;
import by.bsuir.financeapp.exception.ApiException;
import by.bsuir.financeapp.repo.CounterpartyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.CounterpartyRequest;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.CounterpartyResponse;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.SimpleOk;

@Service
public class CounterpartyService {

    private static final String UNP_REGEX = "^\\d{9}$";

    private final CounterpartyRepository counterpartyRepository;

    public CounterpartyService(CounterpartyRepository counterpartyRepository) {
        this.counterpartyRepository = counterpartyRepository;
    }

    public List<CounterpartyResponse> getCounterparties(Integer userId) {
        return counterpartyRepository.findByUserIdOrderByNameAsc(userId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public CounterpartyResponse createCounterparty(Integer userId, CounterpartyRequest request) {
        CounterpartyEntity entity = new CounterpartyEntity();
        applyValidatedFields(entity, request, userId);
        return toResponse(counterpartyRepository.save(entity));
    }

    @Transactional
    public CounterpartyResponse updateCounterparty(Integer userId, Integer counterpartyId, CounterpartyRequest request) {
        CounterpartyEntity entity = counterpartyRepository.findByIdAndUserId(counterpartyId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Контрагент не найден"));
        applyValidatedFields(entity, request, userId);
        return toResponse(counterpartyRepository.save(entity));
    }

    @Transactional
    public SimpleOk deleteCounterparty(Integer counterpartyId, Integer userId) {
        CounterpartyEntity entity = counterpartyRepository.findByIdAndUserId(counterpartyId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Контрагент не найден"));
        counterpartyRepository.delete(entity);
        return new SimpleOk(true);
    }

    private CounterpartyResponse toResponse(CounterpartyEntity entity) {
        return new CounterpartyResponse(
                entity.getId(), entity.getName(), entity.getUnp(), entity.getLegalForm(),
                entity.getLegalAdress(), entity.getContactPerson(), entity.getPhone(),
                entity.getEmail(), entity.getNotes(), entity.getIsActive(), entity.getUserId()
        );
    }

    private void applyValidatedFields(CounterpartyEntity entity, CounterpartyRequest request, Integer userId) {
        entity.setUserId(userId);
        entity.setName(validateName(request.name()));
        entity.setUnp(validateUnp(request.unp()));
        entity.setLegalForm(normalizeOptionalField(request.legalForm()));
        entity.setLegalAdress(normalizeOptionalField(request.legalAdress()));
        entity.setContactPerson(normalizeOptionalField(request.contactPerson()));
        entity.setPhone(normalizeOptionalField(request.phone()));
        entity.setEmail(normalizeOptionalField(request.email()));
        entity.setNotes(normalizeOptionalField(request.notes()));
        entity.setIsActive(request.isActive() == null ? Boolean.TRUE : request.isActive());
    }

    private String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Название контрагента не может быть пустым");
        }
        return name.trim();
    }

    private String validateUnp(String unp) {
        if (unp == null || unp.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "УНП обязателен");
        }
        String normalized = unp.trim();
        if (!normalized.matches(UNP_REGEX)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "УНП должен содержать ровно 9 цифр");
        }
        return normalized;
    }

    private String normalizeOptionalField(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
