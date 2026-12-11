using Solutec.Frontend.Models.Workflow;

namespace Solutec.Frontend.Models.Project;

public record CreateProjectRequest(
    string Name,
    string Phone,
    string? Email,
    string Address,
    string Location,
    string ProjectDeadline,
    bool IsAfterSale,
    List<CreateProjectItemRequest> Items);

public record CreateProjectItemRequest(long ItemId, int Amount);

public record ProjectCreatedDto(long Id, string Name);

public record UpdateProjectRequest(
    string Name,
    string Phone,
    string? Email,
    string Address,
    string Location,
    string ProjectDeadline);

public record CompleteStepRequest(long EmployeeId);

public record UpdateProjectStepRequest(
    long EmployeeId,
    string Title,
    Role RoleAssigned,
    string? StartDate,
    List<string> ArrivingAndEndDates,
    string? ProviderName);

public record ProjectItemStepRequest(long? Id, string Title, StageStatus Stage, Role RoleAssigned);

public record UpdateProjectItemRequest(
    long EmployeeId,
    long ItemId,
    int Amount,
    List<ProjectItemStepRequest> Steps);