package dk.via.solutec.Model;

import com.fasterxml.jackson.annotation.JsonFormat;
import dk.via.solutec.Model.Project.StageStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "project_steps")
@Getter
@Setter
@NoArgsConstructor
public class ProjectStep {

    /**
     * step of an item inside a specific project, it's a copy from the items workflow when the item gets added to a project
     * so that the original items workflow does not get changed.
     */

    // own id not the same of the original
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    //rest is copied

    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private StageStatus stage;

    @Enumerated(EnumType.STRING)
    private Role roleAssigned;


    private Boolean isCompleted = false;

    @JsonFormat(pattern = "dd-MM-yyyy")
    private Date completedAt;

    private String completedBy;

    @JsonFormat(pattern = "dd-MM-yyyy")
    private Date startDate;

    @JsonFormat(pattern = "dd-MM-yyyy")
    @ElementCollection
    @CollectionTable(name = "project_step_dates", joinColumns = @JoinColumn(name = "project_step_id"))
    @Column(name = "step_arriving_end_dates")
    private List<Date> arrivingAndEndDates = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "provider_name")
    private Provider provider;


    //project copy of a workflow step
    public ProjectStep(Step template) {
        this.title = template.getTitle();
        this.description = template.getDescription();
        this.stage = template.getStage();
        this.roleAssigned = template.getRoleAssigned();
        this.isCompleted = false;
        this.startDate = template.getStartDate();
        // New list, so the copy doesn't share the same list object with the template
        this.arrivingAndEndDates = template.getArrivingAndEndDates() == null
                ? new ArrayList<>()
                : new ArrayList<>(template.getArrivingAndEndDates());
        this.provider = template.getProvider();
    }




}
