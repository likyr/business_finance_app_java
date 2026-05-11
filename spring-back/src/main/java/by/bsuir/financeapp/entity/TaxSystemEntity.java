package by.bsuir.financeapp.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "tax_system")
public class TaxSystemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "system_name", nullable = false, length = 255)
    private String systemName;

    @OneToMany(mappedBy = "taxSystem")
    private List<OrganisationEntity> organisations;

    @OneToMany(mappedBy = "taxSystem")
    private List<TaxRateEntity> taxRates;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getSystemName() {
        return systemName;
    }

    public void setSystemName(String systemName) {
        this.systemName = systemName;
    }
}

