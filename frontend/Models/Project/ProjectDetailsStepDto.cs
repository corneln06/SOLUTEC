using Solutec.Frontend.Models.Workflow;

namespace Solutec.Frontend.Models.Project;

public record ProjectDetailsStepDto(long Id,
    string Title,
    string? Description,
    StageStatus Stage,
    Role RoleAssigned,
    bool? IsCompleted,
    string? CompletedAt,
    string? CompletedBy,
    string? StartDate,
    List<string>? ArrivingAndEndDates,
    string? ProviderName);