package by.bsuir.financeapp.api;

import by.bsuir.financeapp.security.CurrentUser;
import by.bsuir.financeapp.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static by.bsuir.financeapp.dto.CompanyDtos.CompanyResponse;
import static by.bsuir.financeapp.dto.CompanyDtos.CompanyUpdateRequest;

@RestController
@RequestMapping("/api/company")
public class CompanyApi {

    private final CompanyService companyService;

    public CompanyApi(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public CompanyResponse getCompany() {
        return companyService.getCompany(CurrentUser.requireUserId());
    }

    @PutMapping
    public CompanyResponse updateCompany(@Valid @RequestBody CompanyUpdateRequest request) {
        return companyService.updateCompany(CurrentUser.requireUserId(), request);
    }

    @GetMapping("/options/tax-systems")
    public List<String> getTaxSystems() {
        return companyService.getTaxSystems();
    }

    @GetMapping("/options/regions")
    public List<String> getRegions() {
        return companyService.getRegions();
    }

    @GetMapping("/options/activity-types")
    public List<String> getActivityTypes() {
        return companyService.getActivityTypes();
    }
}
