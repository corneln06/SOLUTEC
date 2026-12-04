using Solutec.Frontend.Models.Workflow;

namespace Solutec.Frontend.Models.Project;

// this project Dto is only used to render the get all list
public record ProjectDto(
    long Id,
    string Name,
    string Location,
    DateOnly ProjectDeadline,
    bool ProjectIsAfterSale,
    StageStatus Status,
    bool IsCompleted
);
