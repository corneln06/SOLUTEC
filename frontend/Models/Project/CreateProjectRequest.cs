namespace Solutec.Frontend.Models.Project;

public record CreateProjectRequest(
    string Name,
    string Phone,
    string? Email,
    string Location,
    string? ProjectStart,
    string ProjectDeadline);