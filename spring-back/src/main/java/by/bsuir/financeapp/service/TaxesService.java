package by.bsuir.financeapp.service;

import by.bsuir.financeapp.entity.ActivityEntity;
import by.bsuir.financeapp.entity.IncomeEntity;
import by.bsuir.financeapp.entity.OrganisationEntity;
import by.bsuir.financeapp.entity.RegionEntity;
import by.bsuir.financeapp.entity.TaxRateEnEntity;
import by.bsuir.financeapp.entity.TaxRateEntity;
import by.bsuir.financeapp.entity.TaxSystemEntity;
import by.bsuir.financeapp.entity.UserEntity;
import by.bsuir.financeapp.exception.ApiException;
import by.bsuir.financeapp.repo.ActivityRepository;
import by.bsuir.financeapp.repo.IncomeRepository;
import by.bsuir.financeapp.repo.OrganisationRepository;
import by.bsuir.financeapp.repo.RegionRepository;
import by.bsuir.financeapp.repo.TaxRateEnRepository;
import by.bsuir.financeapp.repo.TaxRateRepository;
import by.bsuir.financeapp.repo.TaxSystemRepository;
import by.bsuir.financeapp.repo.UserRepository;
import by.bsuir.financeapp.util.PeriodUtils;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static by.bsuir.financeapp.dto.TaxDtos.IncomeTaxTypeResponse;
import static by.bsuir.financeapp.dto.TaxDtos.IncomeTaxTypeUpdate;
import static by.bsuir.financeapp.dto.TaxDtos.TaxReportRequest;
import static by.bsuir.financeapp.dto.TaxDtos.TaxResponse;
import static by.bsuir.financeapp.dto.TaxDtos.UnifiedTaxRateResponse;
import static by.bsuir.financeapp.dto.TaxDtos.UnifiedTaxRateUpdate;
import static by.bsuir.financeapp.dto.TaxDtos.UpdateIncomeTaxTypesResponse;
import static by.bsuir.financeapp.dto.TaxDtos.UpdateUnifiedTaxRateResponse;

@Service
public class TaxesService {

    private static final BigDecimal INCOME_THRESHOLD = new BigDecimal("500000");

    private final UserRepository userRepository;
    private final OrganisationRepository organisationRepository;
    private final IncomeRepository incomeRepository;
    private final TaxRateRepository taxRateRepository;
    private final TaxRateEnRepository taxRateEnRepository;
    private final TaxSystemRepository taxSystemRepository;
    private final RegionRepository regionRepository;
    private final ActivityRepository activityRepository;
    private final CurrencyConversionService currencyConversion;

    public TaxesService(
            UserRepository userRepository,
            OrganisationRepository organisationRepository,
            IncomeRepository incomeRepository,
            TaxRateRepository taxRateRepository,
            TaxRateEnRepository taxRateEnRepository,
            TaxSystemRepository taxSystemRepository,
            RegionRepository regionRepository,
            ActivityRepository activityRepository,
            CurrencyConversionService currencyConversion
    ) {
        this.userRepository = userRepository;
        this.organisationRepository = organisationRepository;
        this.incomeRepository = incomeRepository;
        this.taxRateRepository = taxRateRepository;
        this.taxRateEnRepository = taxRateEnRepository;
        this.taxSystemRepository = taxSystemRepository;
        this.regionRepository = regionRepository;
        this.activityRepository = activityRepository;
        this.currencyConversion = currencyConversion;
    }

    public List<TaxResponse> getTaxes(Integer userId, String periodType, String period) {
        LocalDate[] range = PeriodUtils.parsePeriod(periodType, period);
        OrganisationEntity organisation = getOrganisationForUser(userId);
        BigDecimal totalIncome = getIncomeForPeriod(userId, range[0], range[1]);
        return calculateTaxes(organisation, totalIncome, periodType);
    }

    public ResponseEntity<byte[]> createTaxReport(Integer userId, TaxReportRequest request) {
        LocalDate[] range = PeriodUtils.parsePeriod("quarter", request.period());
        OrganisationEntity organisation = getOrganisationForUser(userId);
        List<BigDecimal> monthlyTaxes = new ArrayList<>();
        LocalDate currentMonthStart = range[0];
        for (int i = 0; i < 3; i++) {
            LocalDate monthEnd = currentMonthStart.plusMonths(1);
            BigDecimal monthIncome = getIncomeForPeriod(userId, currentMonthStart, monthEnd);
            BigDecimal monthTax = calculateTaxes(organisation, monthIncome, "month").stream()
                    .map(TaxResponse::amount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            monthlyTaxes.add(monthTax);
            currentMonthStart = monthEnd;
        }
        BigDecimal quarterTaxTotal = monthlyTaxes.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        byte[] reportBytes = buildReportFromTemplate(request.period(), monthlyTaxes, quarterTaxTotal);
        String filename = "tax_report_" + request.period().replace("-", "_") + ".docx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(reportBytes);
    }

    public List<IncomeTaxTypeResponse> getIncomeTaxTypes() {
        return taxRateRepository.findAll().stream()
                .map(rate -> new IncomeTaxTypeResponse(rate.getTaxType(), rate.getTaxRate()))
                .toList();
    }

    @Transactional
    public UpdateIncomeTaxTypesResponse updateIncomeTaxTypes(List<IncomeTaxTypeUpdate> taxTypes) {
        int updatedCount = 0;
        List<String> notFoundTypes = new ArrayList<>();
        for (IncomeTaxTypeUpdate update : taxTypes) {
            List<TaxRateEntity> matching = taxRateRepository.findAll().stream()
                    .filter(rate -> rate.getTaxType().equals(update.name()))
                    .toList();
            if (matching.isEmpty()) {
                notFoundTypes.add(update.name());
                continue;
            }
            for (TaxRateEntity rate : matching) {
                rate.setTaxRate(update.value());
                taxRateRepository.save(rate);
                updatedCount++;
            }
        }
        String message = notFoundTypes.isEmpty()
                ? "Типы подоходного налога успешно обновлены"
                : "Обновлено типов: " + updatedCount + ". Не найдены типы: " + String.join(", ", notFoundTypes);
        return new UpdateIncomeTaxTypesResponse(true, message);
    }

    public List<UnifiedTaxRateResponse> getUnifiedTaxRates() {
        return taxRateEnRepository.findAll().stream()
                .map(rate -> new UnifiedTaxRateResponse(
                        rate.getRegionId() != null ? regionRepository.findById(rate.getRegionId()).map(RegionEntity::getRegionName).orElse(null) : null,
                        rate.getActivityId() != null ? activityRepository.findById(rate.getActivityId()).map(ActivityEntity::getActivityName).orElse(null) : null,
                        rate.getTaxRate()
                ))
                .toList();
    }

    @Transactional
    public UpdateUnifiedTaxRateResponse updateUnifiedTaxRate(UnifiedTaxRateUpdate request) {
        RegionEntity region = regionRepository.findByRegionName(request.region())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Регион '" + request.region() + "' не найден в справочнике"));
        ActivityEntity activity = activityRepository.findByActivityName(request.activityType())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Вид деятельности '" + request.activityType() + "' не найден в справочнике"));

        TaxRateEnEntity entity = taxRateEnRepository.findByRegionIdAndActivityId(region.getId(), activity.getId())
                .orElseGet(TaxRateEnEntity::new);
        entity.setRegionId(region.getId());
        entity.setActivityId(activity.getId());
        entity.setTaxRate(request.rate());
        taxRateEnRepository.save(entity);

        return new UpdateUnifiedTaxRateResponse(true, "Ставка единого налога успешно обновлена",
                request.region(), request.activityType(), request.rate());
    }

    private OrganisationEntity getOrganisationForUser(Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
        if (user.getOrganisationId() == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Информация об организации не найдена");
        }
        return organisationRepository.findById(user.getOrganisationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Информация об организации не найдена"));
    }

    private BigDecimal getIncomeForPeriod(Integer userId, LocalDate start, LocalDate end) {
        return incomeRepository.findByUserIdAndDateGreaterThanEqualAndDateLessThan(userId, start, end).stream()
                .map(i -> currencyConversion.convertToByn(i.getAmount(), i.getCurrency(), i.getDate()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<TaxResponse> calculateTaxes(OrganisationEntity organisation, BigDecimal totalIncome, String periodType) {
        if (organisation.getTaxSystemId() == null) {
            return List.of();
        }

        String systemName = organisation.getTaxSystemId() != null
                ? taxSystemRepository.findById(organisation.getTaxSystemId()).map(TaxSystemEntity::getSystemName).orElse("")
                : "";
        if (isUnifiedTaxSystem(systemName)) {
            if (organisation.getActivityId() == null || organisation.getRegionId() == null) {
                return List.of();
            }
            TaxRateEnEntity taxRateEn = taxRateEnRepository.findByRegionIdAndActivityId(organisation.getRegionId(), organisation.getActivityId())
                    .orElse(null);
            if (taxRateEn == null) {
                return List.of();
            }
            BigDecimal multiplier = "quarter".equals(periodType) ? BigDecimal.valueOf(3) : BigDecimal.ONE;
            return List.of(new TaxResponse(taxRateEn.getTaxRateId(), "Единый налог", taxRateEn.getTaxRate().multiply(multiplier)));
        }

        if (totalIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return List.of();
        }

        String taxType = totalIncome.compareTo(INCOME_THRESHOLD) <= 0 ? "основная ставка" : "повышенная ставка";
        TaxRateEntity rate = taxRateRepository.findByTaxSystemIdAndTaxType(organisation.getTaxSystemId(), taxType)
                .or(() -> taxRateRepository.findByTaxSystemId(organisation.getTaxSystemId()).stream().findFirst())
                .orElse(null);
        if (rate == null) {
            return List.of();
        }
        BigDecimal amount = totalIncome.multiply(rate.getTaxRate()).divide(BigDecimal.valueOf(100));
        return List.of(new TaxResponse(rate.getId(), rate.getTaxType(), amount));
    }

    private boolean isUnifiedTaxSystem(String taxSystemName) {
        String lower = taxSystemName == null ? "" : taxSystemName.trim().toLowerCase();
        return lower.equals("единая система")
                || lower.equals("единая система налогообложения")
                || lower.contains("единая");
    }

    private byte[] buildReportFromTemplate(String period, List<BigDecimal> monthlyTaxes, BigDecimal quarterTaxTotal) {
        String[] periodParts = period.split("-");
        if (periodParts.length != 2 || !periodParts[1].startsWith("Q")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Некорректный формат квартала. Используйте YYYY-QN.");
        }

        String year = periodParts[0];
        String quarter = periodParts[1].substring(1);
        LocalDate today = LocalDate.now();
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("{{QUARTER_LABEL}}", quarter);
        placeholders.put("{{YEAR4}}", year);
        placeholders.put("{{MONTH1_TAX}}", monthlyTaxes.get(0).toPlainString());
        placeholders.put("{{MONTH2_TAX}}", monthlyTaxes.get(1).toPlainString());
        placeholders.put("{{MONTH3_TAX}}", monthlyTaxes.get(2).toPlainString());
        placeholders.put("{{QUARTER_TAX_TOTAL}}", quarterTaxTotal.toPlainString());
        placeholders.put("{{DAY}}", String.valueOf(today.getDayOfMonth()));
        placeholders.put("{{MONTH_NUM}}", String.valueOf(today.getMonthValue()));

        try (InputStream inputStream = new ClassPathResource("templates/template.docx").getInputStream();
             XWPFDocument document = new XWPFDocument(inputStream);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                replaceInParagraph(paragraph, placeholders);
            }
            for (XWPFTable table : document.getTables()) {
                replaceInTable(table, placeholders);
            }

            document.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка генерации отчета: " + ex.getMessage());
        }
    }

    private void replaceInTable(XWPFTable table, Map<String, String> placeholders) {
        for (XWPFTableRow row : table.getRows()) {
            for (XWPFTableCell cell : row.getTableCells()) {
                for (XWPFParagraph paragraph : cell.getParagraphs()) {
                    replaceInParagraph(paragraph, placeholders);
                }
                for (XWPFTable nestedTable : cell.getTables()) {
                    replaceInTable(nestedTable, placeholders);
                }
            }
        }
    }

    private void replaceInParagraph(XWPFParagraph paragraph, Map<String, String> placeholders) {
        String text = paragraph.getText();
        if (text == null || text.isBlank()) {
            return;
        }

        String replaced = text;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            replaced = replaced.replace(entry.getKey(), entry.getValue());
        }
        if (replaced.equals(text)) {
            return;
        }

        List<XWPFRun> runs = paragraph.getRuns();
        if (runs == null || runs.isEmpty()) {
            paragraph.createRun().setText(replaced, 0);
            return;
        }

        XWPFRun firstRun = runs.get(0);
        firstRun.setText("", 0);
        int runsCount = runs.size();
        for (int i = runsCount - 1; i > 0; i--) {
            paragraph.removeRun(i);
        }
        firstRun.setText(replaced, 0);
    }
}
