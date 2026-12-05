using System.Text.Json.Serialization;

namespace Solutec.Frontend.Models.Provider;

public record CreateProviderRequest(
    [property: JsonPropertyName("provider")] string ProviderName);

public record UpdateProviderRequest(
    [property: JsonPropertyName("provider")] string ProviderName);