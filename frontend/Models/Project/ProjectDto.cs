using Solutec.Frontend.Models.Workflow;
using System.Text.Json.Serialization;
using Solutec.Frontend.Services.Utils;

namespace Solutec.Frontend.Models.Project;

// One project card on the dashboard. Matches ProjectSummaryDto from GET api/v1/projects:
// the step counts are already calculated by the backend, so no items or steps are sent.
public record ProjectDto(
    long Id,
    string Name,
    string Location,
    [property: JsonConverter(typeof(DdMmYyyyDateConverter))] DateOnly ProjectDeadline,
    bool? IsAfterSale,
    StageStatus Stage,
    int StepsDone,
    int StepsTotal
)
{
    public int StepsPending => StepsTotal - StepsDone;
}
