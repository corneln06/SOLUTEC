namespace Solutec.Frontend.Models.Project;

public record CreateProjectItemRequest(long ItemId, int Amount);

public record CreateProjectRequest(
    string Name,
    string Phone,
    string? Email,
    string Address,
    string Location,
    string ProjectStart,
    string ProjectDeadline,
    bool IsAfterSale,
    List<CreateProjectItemRequest> Items);

public record UpdateProjectRequest(
    string Name,
    string Phone,
    string? Email,
    string Address,
    string Location,
    string ProjectStart,
    string ProjectDeadline,
    bool IsAfterSale);