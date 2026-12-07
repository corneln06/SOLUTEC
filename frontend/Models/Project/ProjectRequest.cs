namespace Solutec.Frontend.Models.Project;

public record CreateProjectRequest(
    string Name,
    string ClientName,
    string Phone,
    string? Email,
    string Address,
    string Location,
    string ProjectDeadline,
    bool IsAfterSale);

public record CreateProjectItemRequest(long ItemId, int Amount);

public record ProjectCreatedDto(long Id, string Name);