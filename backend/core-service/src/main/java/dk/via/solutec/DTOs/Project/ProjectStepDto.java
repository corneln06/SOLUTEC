package dk.via.solutec.DTOs.Project;

import com.fasterxml.jackson.annotation.JsonFormat;
import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.ProjectStep;
import dk.via.solutec.Model.Role;

import java.util.Date;

//this is what the project details page receives for one step of an item inside the project

public record ProjectStepDto(
    Long id,
    String title,
    String description,
    StageStatus stage,
    Role roleAssigned,
    Boolean isCompleted,
    @JsonFormat(pattern = "dd-MM-yyyy") Date completedAt,
    String completedBy
) {
    public static ProjectStepDto from(ProjectStep step) {
        return new ProjectStepDto(step.getId(), step.getTitle(), step.getDescription(),
            step.getStage(), step.getRoleAssigned(), step.getIsCompleted(),
            step.getCompletedAt(), step.getCompletedBy());
    }
}
