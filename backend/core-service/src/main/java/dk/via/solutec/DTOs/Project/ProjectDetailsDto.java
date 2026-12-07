package dk.via.solutec.DTOs.Project;

import com.fasterxml.jackson.annotation.JsonFormat;
import dk.via.solutec.Model.Project.Project;
import dk.via.solutec.Model.Project.StageStatus;

import java.util.Date;
import java.util.List;

//what the project details page needs in one response
//the project detials plus its items and their step
public record ProjectDetailsDto(
        Long id,
        String name,
        String phone,
        String email,
        String address,
        String location,
        @JsonFormat(pattern = "dd-MM-yyyy") Date projectStart,
        @JsonFormat(pattern = "dd-MM-yyyy") Date projectDeadline,
        Boolean isAfterSale,
        StageStatus stage,
        List<ProjectItemDto> items
) {
    public static ProjectDetailsDto from(Project project) {
        return new ProjectDetailsDto(project.getId(), project.getName(), project.getPhone(),
                project.getEmail(), project.getAddress(), project.getLocation().getLocation(),
                project.getProjectStart(), project.getProjectDeadline(), project.getIsAfterSale(),
                project.getStage(), project.getItems().stream().map(ProjectItemDto::from).toList());
    }
}
