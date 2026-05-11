package by.bsuir.financeapp.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "regions")
public class RegionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "region_name", nullable = false, length = 255)
    private String regionName;

    @OneToMany(mappedBy = "region")
    private List<OrganisationEntity> organisations;

    @OneToMany(mappedBy = "region")
    private List<TaxRateEnEntity> taxRatesEn;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }
}

