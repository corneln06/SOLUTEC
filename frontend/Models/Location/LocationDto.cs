using System.Text.Json.Serialization;

namespace Solutec.Frontend.Models.Location;

public record LocationDto(
    [property: JsonPropertyName("location")] string LocationName,
    string? AreaCovered,
    int ProjectCount = 0);