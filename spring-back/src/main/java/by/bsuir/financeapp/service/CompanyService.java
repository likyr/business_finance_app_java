package by.bsuir.financeapp.service;

import by.bsuir.financeapp.dto.CompanyDtos;
import by.bsuir.financeapp.entity.ActivityEntity;
import by.bsuir.financeapp.entity.OrganisationEntity;
import by.bsuir.financeapp.entity.RegionEntity;
import by.bsuir.financeapp.entity.TaxSystemEntity;
import by.bsuir.financeapp.entity.UserEntity;
import by.bsuir.financeapp.exception.ApiException;
import by.bsuir.financeapp.repo.ActivityRepository;
import by.bsuir.financeapp.repo.OrganisationRepository;
import by.bsuir.financeapp.repo.RegionRepository;
import by.bsuir.financeapp.repo.TaxSystemRepository;
import by.bsuir.financeapp.repo.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

import static by.bsuir.financeapp.dto.CompanyDtos.CompanyResponse;
import static by.bsuir.financeapp.dto.CompanyDtos.CompanyUpdateRequest;

@Service
public class CompanyService {

    private final UserRepository userRepository;
    private final OrganisationRepository organisationRepository;
    private final TaxSystemRepository taxSystemRepository;
    private final RegionRepository regionRepository;
    private final ActivityRepository activityRepository;

    public CompanyService(
            UserRepository userRepository,
            OrganisationRepository organisationRepository,
            TaxSystemRepository taxSystemRepository,
            RegionRepository regionRepository,
            ActivityRepository activityRepository
    ) {
        this.userRepository = userRepository;
        this.organisationRepository = organisationRepository;
        this.taxSystemRepository = taxSystemRepository;
        this.regionRepository = regionRepository;
        this.activityRepository = activityRepository;
    }

    public CompanyResponse getCompany(Integer userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
        if (user.getOrganisationId() == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Информация об организации не найдена");
        }
        OrganisationEntity organisation = organisationRepository.findById(user.getOrganisationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Информация об организации не найдена"));
        return toCompanyResponse(organisation);
    }

    public CompanyResponse updateCompany(Integer userId, CompanyUpdateRequest request) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Некорректные данные компании"));

        TaxSystemEntity taxSystem = taxSystemRepository.findBySystemName(request.taxSystem())
                .orElseThrow(() -> validationError("tax_system", "Система налогообложения не найдена в списке доступных"));
        RegionEntity region = regionRepository.findByRegionName(request.region())
                .orElseThrow(() -> validationError("region", "Регион не найден в списке доступных"));

        ActivityEntity activity = null;
        String activityType = normalizeActivityType(request.activityType());
        if (isUnifiedTaxSystem(taxSystem.getSystemName())) {
            if (activityType == null) {
                throw validationError("activity_type", "Вид деятельности обязателен для единой системы налогообложения");
            }
            activity = activityRepository.findByActivityName(activityType)
                    .orElseThrow(() -> validationError("activity_type", "Вид деятельности не найден в списке доступных"));
        }

        if (user.getOrganisationId() == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Информация об организации не найдена для данного пользователя");
        }

        OrganisationEntity organisation = organisationRepository.findById(user.getOrganisationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Информация об организации не найдена для данного пользователя"));

        organisation.setName(request.companyName());
        organisation.setUnp(request.unp());
        organisation.setTaxSystemId(taxSystem.getId());
        organisation.setRegionId(region.getId());
        organisation.setActivityId(activity != null ? activity.getId() : null);
        organisationRepository.save(organisation);

        return toCompanyResponse(organisation);
    }

    public List<String> getTaxSystems() {
        return taxSystemRepository.findAll().stream().map(TaxSystemEntity::getSystemName).toList();
    }

    public List<String> getRegions() {
        return regionRepository.findAll().stream().map(RegionEntity::getRegionName).toList();
    }

    public List<String> getActivityTypes() {
        return activityRepository.findAll().stream().map(ActivityEntity::getActivityName).toList();
    }

    private CompanyResponse toCompanyResponse(OrganisationEntity organisation) {
        String taxSystem = organisation.getTaxSystemId() != null
                ? taxSystemRepository.findById(organisation.getTaxSystemId()).map(TaxSystemEntity::getSystemName).orElse(null)
                : null;
        String region = organisation.getRegionId() != null
                ? regionRepository.findById(organisation.getRegionId()).map(RegionEntity::getRegionName).orElse(null)
                : null;
        String activity = organisation.getActivityId() != null
                ? activityRepository.findById(organisation.getActivityId()).map(ActivityEntity::getActivityName).orElse(null)
                : null;

        return new CompanyResponse(taxSystem, organisation.getName(), organisation.getUnp(), region, activity);
    }

    private ApiException validationError(String field, String message) {
        return new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, List.of(
                new CompanyDtos.ErrorDetail(List.of("body", field), message, "value_error")
        ));
    }

    private boolean isUnifiedTaxSystem(String taxSystemName) {
        String lower = taxSystemName == null ? "" : taxSystemName.trim().toLowerCase();
        return lower.equals("единая система")
                || lower.equals("единая система налогообложения")
                || lower.contains("единая");
    }

    private String normalizeActivityType(String activityType) {
        if (activityType == null) {
            return null;
        }
        String normalized = activityType.trim();
        if (normalized.isEmpty()
                || normalized.equalsIgnoreCase("undefined")
                || normalized.equalsIgnoreCase("null")) {
            return null;
        }
        return normalized;
    }
}
