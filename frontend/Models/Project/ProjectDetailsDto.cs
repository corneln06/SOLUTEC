using System.Text.Json.Serialization;
using Solutec.Frontend.Models.Workflow;
using Solutec.Frontend.Services.Utils;

namespace Solutec.Frontend.Models.Project;

public record ProjectDetailsDto(
    long Id,
    string Name,
    string Phone,
    string Email,
    string? Address,
    string Location,
    [property: JsonConverter(typeof(DdMmYyyyDateConverter))] DateOnly ProjectStart,
    [property: JsonConverter(typeof(DdMmYyyyDateConverter))] DateOnly ProjectDeadline,
    bool? IsAfterSale,
    StageStatus Stage,
    List<ProjectDetailsItemDto> Items
)
{
    public int ItemsLeft => Items.Count(i => !i.Completed);
}

