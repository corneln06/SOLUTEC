using System.ComponentModel.DataAnnotations;
using System.Text.Json.Serialization;
using Solutec.Frontend.Models.Step;

namespace Solutec.Frontend.Models.Workflow;

[JsonConverter(typeof(JsonStringEnumConverter<StageStatus>))]
public enum StageStatus
{
    PLANNING_AND_BUDGET,
    BUILDING,
    INSTALL,
    CLOSURE,
    AFTERSERVICE
}

[JsonConverter(typeof(JsonStringEnumConverter<Role>))]
public enum Role
{
    ADMIN,
    WORKSHOP,
    SURVEYOR
}

public record ItemDto(
    long Id,
    string Name,
    String DateAdded,
    List<StepDto> ItemWorkflow, 
    bool IsTemplate
);

public record CreateItemDto(
    string Name,
    String? DateAdded,
    [Required, MinLength(1)] List<long> ItemWorkflow,
    bool IsTemplate
);

public record UpdateItemDto(
    string Name,
    [Required, MinLength(1)] List<long> ItemWorkflow
);