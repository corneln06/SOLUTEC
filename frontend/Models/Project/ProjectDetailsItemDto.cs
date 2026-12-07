using Solutec.Frontend.Models.Project;

public record ProjectDetailsItemDto(
    long Id,
    long ItemId,
    string ItemName,
    int Amount,
    int StepsDone,
    int StepsTotal,
    bool Completed,
    List<ProjectDetailsStepDto> Steps
);