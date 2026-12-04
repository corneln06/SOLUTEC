package dk.via.solutec.Model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Boolean isTemplate = false;

    @JsonFormat(pattern = "dd-MM-yyyy")
    private Date dateAdded;

    @OneToMany
    @JoinTable(
            name = "item_steps_workflow",
            joinColumns = @JoinColumn(name = "item_id"),
            inverseJoinColumns = @JoinColumn(name = "step_id")
    )
    @OrderColumn(name = "step_order") // with this line steps will be retrieved on the same time that they were saved
    private List<Step> itemWorkflow = new ArrayList<>();

    public Item(String name, Date dateAdded, List<Step> itemWorkflow, Boolean isTemplate) {
        this.name = name;
        this.dateAdded = dateAdded;
        setItemWorkflow(itemWorkflow);
        this.isTemplate = isTemplate != null ? isTemplate : false;
    }

    public Item(String name, Date dateAdded, List<Step> itemWorkflow) {
        this(name, dateAdded, itemWorkflow, false);
    }

    public void setItemWorkflow(List<Step> steps) {
        List<Step> sorted = new ArrayList<>(steps);
        sorted.sort(Comparator.comparing(Step::getStage));
        this.itemWorkflow.clear();
        this.itemWorkflow.addAll(sorted);
    }
}
