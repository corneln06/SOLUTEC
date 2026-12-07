package dk.via.solutec.DTOs.Project;

import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.ProjectStep;
import dk.via.solutec.Model.Role;

//this is what the project details page receives for one step of an item inside the project
public record ProjectStepDto(
        Long id,
        String title,
        String description,
        StageStatus stage,
        Role roleAssigned,
        Boolean isCompleted
){

    public static ProjectStepDto from(ProjectStep step) {
        return new ProjectStepDto(step.getId(), step.getTitle(), step.getDescription(),
                step.getStage(), step.getRoleAssigned(), step.getIsCompleted());
    }

}
