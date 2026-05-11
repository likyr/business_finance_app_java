package by.bsuir.financeapp.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tax_rates")
public class TaxRateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tax_system_id")
    private Integer taxSystemId;

    @Column(name = "tax_type", nullable = false, length = 255)
    private String taxType;

    @Column(name = "tax_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal taxRate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_system_id", insertable = false, updatable = false)
    private TaxSystemEntity taxSystem;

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

    public String getTaxType() {
        return taxType;
    }

    public void setTaxType(String taxType) {
        this.taxType = taxType;
    }

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }

    public TaxSystemEntity getTaxSystem() {
        return taxSystem;
    }

    public void setTaxSystem(TaxSystemEntity taxSystem) {
        this.taxSystem = taxSystem;
    }
}

