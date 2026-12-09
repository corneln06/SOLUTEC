package dk.via.solutec.DTOs.Project;

import com.fasterxml.jackson.annotation.JsonFormat;
import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.ProjectStep;
import dk.via.solutec.Model.Role;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

//this is what the project details page receives for one step of an item inside the project

public record ProjectStepDto(
    Long id,
    String title,
    String description,
    StageStatus stage,
    Role roleAssigned,
    Boolean isCompleted,
    @JsonFormat(pattern = "dd-MM-yyyy") Date completedAt,
    String completedBy,
    @JsonFormat(pattern = "dd-MM-yyyy") Date startDate,
    List<String> arrivingAndEndDates,
    String providerName
) {
    public static ProjectStepDto from(ProjectStep step) {
        SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
        List<String> dates = step.getArrivingAndEndDates() == null
            ? List.of()
            : step.getArrivingAndEndDates().stream().map(format::format).toList();
        return new ProjectStepDto(step.getId(), step.getTitle(), step.getDescription(),
            step.getStage(), step.getRoleAssigned(), step.getIsCompleted(),
            step.getCompletedAt(), step.getCompletedBy(),
            step.getStartDate(), dates,
            step.getProvider() == null ? null : step.getProvider().getProviderName());
    }
}
