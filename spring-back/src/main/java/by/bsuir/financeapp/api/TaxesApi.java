package by.bsuir.financeapp.api;

import by.bsuir.financeapp.security.CurrentUser;
import by.bsuir.financeapp.service.TaxesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static by.bsuir.financeapp.dto.TaxDtos.IncomeTaxTypeResponse;
import static by.bsuir.financeapp.dto.TaxDtos.IncomeTaxTypeUpdate;
import static by.bsuir.financeapp.dto.TaxDtos.TaxReportRequest;
import static by.bsuir.financeapp.dto.TaxDtos.TaxResponse;
import static by.bsuir.financeapp.dto.TaxDtos.UnifiedTaxRateResponse;
import static by.bsuir.financeapp.dto.TaxDtos.UnifiedTaxRateUpdate;
import static by.bsuir.financeapp.dto.TaxDtos.UpdateIncomeTaxTypesResponse;
import static by.bsuir.financeapp.dto.TaxDtos.UpdateUnifiedTaxRateResponse;

@RestController
@RequestMapping("/api/taxes")
public class TaxesApi {

    private final TaxesService taxesService;

    public TaxesApi(TaxesService taxesService) {
        this.taxesService = taxesService;
    }

    @GetMapping
    public List<TaxResponse> getTaxes(
            @RequestParam("period_type") String periodType,
            @RequestParam("period") String period
    ) {
        return taxesService.getTaxes(CurrentUser.requireUserId(), periodType, period);
    }

    @PostMapping("/report")
    public ResponseEntity<byte[]> createTaxReport(@RequestBody TaxReportRequest request) {
        return taxesService.createTaxReport(CurrentUser.requireUserId(), request);
    }

    @GetMapping("/income-tax-types")
    public List<IncomeTaxTypeResponse> getIncomeTaxTypes() {
        return taxesService.getIncomeTaxTypes();
    }

    @PutMapping("/income-tax-types")
    public UpdateIncomeTaxTypesResponse updateIncomeTaxTypes(@RequestBody List<IncomeTaxTypeUpdate> taxTypes) {
        return taxesService.updateIncomeTaxTypes(taxTypes);
    }

    @GetMapping("/unified-tax-rates")
    public List<UnifiedTaxRateResponse> getUnifiedTaxRates() {
        return taxesService.getUnifiedTaxRates();
    }

    @PutMapping("/unified-tax-rates")
    public UpdateUnifiedTaxRateResponse updateUnifiedTaxRate(@RequestBody UnifiedTaxRateUpdate request) {
        return taxesService.updateUnifiedTaxRate(request);
    }
}
