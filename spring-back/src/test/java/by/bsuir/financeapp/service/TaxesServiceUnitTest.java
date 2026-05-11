package by.bsuir.financeapp.service;

import by.bsuir.financeapp.dto.TaxDtos;
import by.bsuir.financeapp.entity.IncomeEntity;
import by.bsuir.financeapp.entity.OrganisationEntity;
import by.bsuir.financeapp.entity.TaxRateEnEntity;
import by.bsuir.financeapp.entity.TaxRateEntity;
import by.bsuir.financeapp.entity.TaxSystemEntity;
import by.bsuir.financeapp.entity.UserEntity;
import by.bsuir.financeapp.repo.ActivityRepository;
import by.bsuir.financeapp.repo.IncomeRepository;
import by.bsuir.financeapp.repo.OrganisationRepository;
import by.bsuir.financeapp.repo.RegionRepository;
import by.bsuir.financeapp.repo.TaxRateEnRepository;
import by.bsuir.financeapp.repo.TaxRateRepository;
import by.bsuir.financeapp.repo.TaxSystemRepository;
import by.bsuir.financeapp.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaxesServiceUnitTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private OrganisationRepository organisationRepository;
    @Mock
    private IncomeRepository incomeRepository;
    @Mock
    private TaxRateRepository taxRateRepository;
    @Mock
    private TaxRateEnRepository taxRateEnRepository;
    @Mock
    private TaxSystemRepository taxSystemRepository;
    @Mock
    private RegionRepository regionRepository;
    @Mock
    private ActivityRepository activityRepository;
    @Mock
    private CurrencyConversionService currencyConversion;

    @InjectMocks
    private TaxesService taxesService;

    @Test
    void getTaxesShouldUseBaseRateWhenIncomeBelowThreshold() {
        int userId = 1;
        int organisationId = 100;
        int taxSystemId = 10;

        UserEntity user = new UserEntity();
        user.setId(userId);
        user.setOrganisationId(organisationId);

        OrganisationEntity organisation = new OrganisationEntity();
        organisation.setId(organisationId);
        organisation.setTaxSystemId(taxSystemId);
        organisation.setName("Org");
        organisation.setUnp("123456789");

        TaxSystemEntity taxSystem = new TaxSystemEntity();
        taxSystem.setId(taxSystemId);
        taxSystem.setSystemName("Общая");

        TaxRateEntity baseRate = new TaxRateEntity();
        baseRate.setId(1000);
        baseRate.setTaxSystemId(taxSystemId);
        baseRate.setTaxType("основная ставка");
        baseRate.setTaxRate(new BigDecimal("10"));

        IncomeEntity income = new IncomeEntity();
        income.setAmount(new BigDecimal("1000.00"));
        income.setCurrency("BYN");
        income.setDate(LocalDate.of(2026, 4, 10));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(organisationRepository.findById(organisationId)).thenReturn(Optional.of(organisation));
        when(incomeRepository.findByUserIdAndDateGreaterThanEqualAndDateLessThan(eq(userId), any(), any()))
                .thenReturn(List.of(income));
        when(currencyConversion.convertToByn(new BigDecimal("1000.00"), "BYN", LocalDate.of(2026, 4, 10)))
                .thenReturn(new BigDecimal("1000.00"));
        when(taxSystemRepository.findById(taxSystemId)).thenReturn(Optional.of(taxSystem));
        when(taxRateRepository.findByTaxSystemIdAndTaxType(taxSystemId, "основная ставка"))
                .thenReturn(Optional.of(baseRate));

        List<TaxDtos.TaxResponse> result = taxesService.getTaxes(userId, "month", "2026-04");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).taxName()).isEqualTo("основная ставка");
        assertThat(result.get(0).amount()).isEqualByComparingTo("100.00");
    }

    @Test
    void getTaxesShouldUseIncreasedRateWhenIncomeAboveThreshold() {
        int userId = 1;
        int organisationId = 100;
        int taxSystemId = 10;

        UserEntity user = new UserEntity();
        user.setId(userId);
        user.setOrganisationId(organisationId);

        OrganisationEntity organisation = new OrganisationEntity();
        organisation.setId(organisationId);
        organisation.setTaxSystemId(taxSystemId);
        organisation.setName("Org");
        organisation.setUnp("123456789");

        TaxSystemEntity taxSystem = new TaxSystemEntity();
        taxSystem.setId(taxSystemId);
        taxSystem.setSystemName("Общая");

        TaxRateEntity highRate = new TaxRateEntity();
        highRate.setId(1001);
        highRate.setTaxSystemId(taxSystemId);
        highRate.setTaxType("повышенная ставка");
        highRate.setTaxRate(new BigDecimal("12"));

        IncomeEntity income = new IncomeEntity();
        income.setAmount(new BigDecimal("600000.00"));
        income.setCurrency("BYN");
        income.setDate(LocalDate.of(2026, 4, 10));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(organisationRepository.findById(organisationId)).thenReturn(Optional.of(organisation));
        when(incomeRepository.findByUserIdAndDateGreaterThanEqualAndDateLessThan(eq(userId), any(), any()))
                .thenReturn(List.of(income));
        when(currencyConversion.convertToByn(new BigDecimal("600000.00"), "BYN", LocalDate.of(2026, 4, 10)))
                .thenReturn(new BigDecimal("600000.00"));
        when(taxSystemRepository.findById(taxSystemId)).thenReturn(Optional.of(taxSystem));
        when(taxRateRepository.findByTaxSystemIdAndTaxType(taxSystemId, "повышенная ставка"))
                .thenReturn(Optional.of(highRate));

        List<TaxDtos.TaxResponse> result = taxesService.getTaxes(userId, "month", "2026-04");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).taxName()).isEqualTo("повышенная ставка");
        assertThat(result.get(0).amount()).isEqualByComparingTo("72000.00");
    }

    @Test
    void getTaxesShouldCalculateUnifiedTaxForQuarter() {
        int userId = 1;
        int organisationId = 100;
        int taxSystemId = 10;

        UserEntity user = new UserEntity();
        user.setId(userId);
        user.setOrganisationId(organisationId);

        OrganisationEntity organisation = new OrganisationEntity();
        organisation.setId(organisationId);
        organisation.setTaxSystemId(taxSystemId);
        organisation.setRegionId(3);
        organisation.setActivityId(4);
        organisation.setName("Org");
        organisation.setUnp("123456789");

        TaxSystemEntity taxSystem = new TaxSystemEntity();
        taxSystem.setId(taxSystemId);
        taxSystem.setSystemName("Единая система налогообложения");

        TaxRateEnEntity unifiedRate = new TaxRateEnEntity();
        unifiedRate.setTaxRateId(88);
        unifiedRate.setRegionId(3);
        unifiedRate.setActivityId(4);
        unifiedRate.setTaxRate(new BigDecimal("250.00"));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(organisationRepository.findById(organisationId)).thenReturn(Optional.of(organisation));
        when(incomeRepository.findByUserIdAndDateGreaterThanEqualAndDateLessThan(eq(userId), any(), any()))
                .thenReturn(List.of());
        when(taxSystemRepository.findById(taxSystemId)).thenReturn(Optional.of(taxSystem));
        when(taxRateEnRepository.findByRegionIdAndActivityId(3, 4)).thenReturn(Optional.of(unifiedRate));

        List<TaxDtos.TaxResponse> result = taxesService.getTaxes(userId, "quarter", "2026-Q2");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).taxName()).isEqualTo("Единый налог");
        assertThat(result.get(0).amount()).isEqualByComparingTo("750.00");
    }

    @Test
    void updateIncomeTaxTypesShouldReturnMessageWithNotFoundItems() {
        TaxRateEntity rate = new TaxRateEntity();
        rate.setId(1);
        rate.setTaxSystemId(10);
        rate.setTaxType("основная ставка");
        rate.setTaxRate(new BigDecimal("10"));

        when(taxRateRepository.findAll()).thenReturn(List.of(rate));
        when(taxRateRepository.save(any(TaxRateEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        List<TaxDtos.IncomeTaxTypeUpdate> updates = List.of(
                new TaxDtos.IncomeTaxTypeUpdate("основная ставка", new BigDecimal("11")),
                new TaxDtos.IncomeTaxTypeUpdate("несуществующая", new BigDecimal("15"))
        );

        TaxDtos.UpdateIncomeTaxTypesResponse result = taxesService.updateIncomeTaxTypes(updates);

        assertThat(result.success()).isTrue();
        assertThat(result.message()).contains("Обновлено типов: 1");
        assertThat(result.message()).contains("Не найдены типы: несуществующая");
        assertThat(rate.getTaxRate()).isEqualByComparingTo("11");
    }
}
