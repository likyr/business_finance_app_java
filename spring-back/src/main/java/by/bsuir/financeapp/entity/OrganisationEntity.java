package by.bsuir.financeapp.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "organisations")
public class OrganisationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tax_system_id")
    private Integer taxSystemId;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false, length = 255)
    private String unp;

    @Column(name = "region_id")
    private Integer regionId;

    @Column(name = "activity_id")
    private Integer activityId;

    @Column(name = "number_of_employees")
    private Integer numberOfEmployees;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_system_id", insertable = false, updatable = false)
    private TaxSystemEntity taxSystem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_id", insertable = false, updatable = false)
    private RegionEntity region;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", insertable = false, updatable = false)
    private ActivityEntity activity;

    @OneToMany(mappedBy = "organisation")
    private List<UserEntity> users;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getTaxSystemId() {
        return taxSystemId;
    }

    public void setTaxSystemId(Integer taxSystemId) {
        this.taxSystemId = taxSystemId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnp() {
        return unp;
    }

    public void setUnp(String unp) {
        this.unp = unp;
    }

    public Integer getRegionId() {
        return regionId;
    }

    public void setRegionId(Integer regionId) {
        this.regionId = regionId;
    }

    public Integer getActivityId() {
        return activityId;
    }

    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }

    public Integer getNumberOfEmployees() {
        return numberOfEmployees;
    }

    public void setNumberOfEmployees(Integer numberOfEmployees) {
        this.numberOfEmployees = numberOfEmployees;
    }

    public TaxSystemEntity getTaxSystem() {
        return taxSystem;
    }

    public void setTaxSystem(TaxSystemEntity taxSystem) {
        this.taxSystem = taxSystem;
    }

    public RegionEntity getRegion() {
        return region;
    }

    public void setRegion(RegionEntity region) {
        this.region = region;
    }

    public ActivityEntity getActivity() {
        return activity;
    }

    public void setActivity(ActivityEntity activity) {
        this.activity = activity;
    }
}

