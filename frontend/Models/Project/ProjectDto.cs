using Solutec.Frontend.Models.Location;
using Solutec.Frontend.Models.Workflow;
using System.Text.Json.Serialization;
using Solutec.Frontend.Services.Utils;

namespace Solutec.Frontend.Models.Project;

// this project Dto is only used to render the get all list
public record ProjectDto(
    long Id,
    string Name,
    LocationDto Location,
    [property: JsonConverter(typeof(DdMmYyyyDateConverter))] DateOnly ProjectDeadline,
    bool ProjectIsAfterSale,
    StageStatus Stage,
    bool IsCompleted,
    List<ProjectItemDto>? Items
)
{
    private IEnumerable<ProjectStepDto> AllSteps =>
        (Items ?? new()).SelectMany(i => i.Steps ?? new());

    public int StepsTotal => AllSteps.Count();
    public int StepsDone => AllSteps.Count(s => s.IsCompleted == true);
    public int StepsPending => StepsTotal - StepsDone;
}

public record ProjectItemDto(
    long Id,
    int Amount,
    List<ProjectStepDto> Steps
);

public record ProjectStepDto(
    long Id,
    string Title,
    StageStatus Stage,
    bool? IsCompleted
);