package by.bsuir.financeapp.api;

import by.bsuir.financeapp.security.CurrentUser;
import by.bsuir.financeapp.service.CounterpartyService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.CounterpartyRequest;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.CounterpartyResponse;
import static by.bsuir.financeapp.dto.ExpenseIncomeDtos.SimpleOk;

@RestController
public class CounterpartyApi {

    private final CounterpartyService counterpartyService;

    public CounterpartyApi(CounterpartyService counterpartyService) {
        this.counterpartyService = counterpartyService;
    }

    @GetMapping("/api/counterparties")
    public List<CounterpartyResponse> getCounterparties() {
        return counterpartyService.getCounterparties(CurrentUser.requireUserId());
    }

    @PostMapping("/api/counterparties")
    @Transactional
    public CounterpartyResponse createCounterparty(@RequestBody CounterpartyRequest request) {
        return counterpartyService.createCounterparty(CurrentUser.requireUserId(), request);
    }

    @PutMapping("/api/counterparties/{counterpartyId}")
    @Transactional
    public CounterpartyResponse updateCounterparty(
            @PathVariable("counterpartyId") Integer counterpartyId,
            @RequestBody CounterpartyRequest request
    ) {
        return counterpartyService.updateCounterparty(CurrentUser.requireUserId(), counterpartyId, request);
    }

    @DeleteMapping("/api/counterparties/{counterpartyId}")
    @Transactional
    public SimpleOk deleteCounterparty(@PathVariable("counterpartyId") Integer counterpartyId) {
        return counterpartyService.deleteCounterparty(counterpartyId, CurrentUser.requireUserId());
    }
}
