using Solutec.Frontend.Models.Provider;
using Solutec.Frontend.Models.Workflow;

namespace Solutec.Frontend.Models.Step;

public record StepDto(
    long Id,
    string Title,
    string Description,
    bool? IsCompleted,
    StageStatus Stage,
    Role RoleAssigned,
    String? StartDate,
    List<String>? ArrivingAndEndDates,
    ProviderDto? Provider
);

public record CreateStepDto(
    string Title,
    string Description,
    StageStatus Stage,
    bool? IsCompleted,
    Role RoleAssigned,
    String? StartDate,
    List<String>? ArrivingAndEndDates,
    String? Provider
);