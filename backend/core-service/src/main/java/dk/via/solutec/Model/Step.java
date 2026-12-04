package dk.via.solutec.Model;

import com.fasterxml.jackson.annotation.JsonFormat;
import dk.via.solutec.Model.Project.StageStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "steps")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Step {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private Boolean isCompleted;
    private StageStatus stage;
    private Role roleAssigned;

    @JsonFormat(pattern = "dd-MM-yyyy")
    private Date startDate;

    @JsonFormat(pattern = "dd-MM-yyyy")
    @ElementCollection
    @CollectionTable(name = "step_dates", joinColumns = @JoinColumn(name = "step_id"))
    @Column(name = "step_arriving_end_dates")
    private List<Date> arrivingAndEndDates = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "provider_name")
    private Provider provider;

    public Step(String title,
                String description,
                Boolean isCompleted,
                StageStatus stage,
                Role roleAssigned,
                Date startDate,
                List<Date> arrivingAndEndDates,
                Provider provider) {
        this.title = title;
        this.description = description;
        this.isCompleted = isCompleted;
        this.stage = stage;
        this.roleAssigned = roleAssigned;
        this.startDate = startDate;
        this.arrivingAndEndDates = arrivingAndEndDates;
        this.provider = provider;
    }
}
