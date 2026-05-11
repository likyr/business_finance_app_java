package by.bsuir.financeapp.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "activities")
public class ActivityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "activity_name", nullable = false, length = 255)
    private String activityName;

    @OneToMany(mappedBy = "activity")
    private List<OrganisationEntity> organisations;

    @OneToMany(mappedBy = "activity")
    private List<TaxRateEnEntity> taxRatesEn;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }
}

