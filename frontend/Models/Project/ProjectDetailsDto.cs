using Solutec.Frontend.Models.Location;
using Solutec.Frontend.Models.Workflow;

namespace Solutec.Frontend.Models.Project;

public record ProjectDetailsDto(
    long Id,
    string Name,
    string? Phone,
    string? Email,
    string? Address,
    LocationDto? Location,
    string? ProjectStart,
    string? ProjectDeadline,
    bool? IsAfterSale,
    StageStatus Stage);