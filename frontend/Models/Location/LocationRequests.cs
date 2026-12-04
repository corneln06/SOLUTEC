using System.Text.Json.Serialization;

namespace Solutec.Frontend.Models.Location;

public record CreateLocationRequest(
    [property: JsonPropertyName("location")] string LocationName);

public record UpdateLocationRequest(
    [property: JsonPropertyName("location")] string LocationName);