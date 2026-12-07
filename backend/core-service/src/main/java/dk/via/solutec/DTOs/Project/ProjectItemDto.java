package dk.via.solutec.DTOs.Project;

import dk.via.solutec.Model.ProjectItem;

import java.util.List;
//when the project details page receives for one item in a project:
//one row in the Items table, with its progress and its own steps
public record ProjectItemDto(
        Long id,
        Long itemId,
        String itemName,
        Integer amount,
        int stepsDone,
        int stepsTotal,
        boolean completed,
        List<ProjectStepDto> steps
) {
    public static ProjectItemDto from(ProjectItem projectItem) {
        List<ProjectStepDto> steps = projectItem.getSteps().stream().map(ProjectStepDto::from).toList();
        int done = (int) steps.stream().filter(s -> Boolean.TRUE.equals(s.isCompleted())).count();
        return new ProjectItemDto(projectItem.getId(), projectItem.getItem().getId(),
                projectItem.getItem().getName(), projectItem.getAmount(),
                done, steps.size(), !steps.isEmpty() && done == steps.size(), steps);
    }
}
