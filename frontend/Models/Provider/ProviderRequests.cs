using System.Text.Json.Serialization;

namespace Solutec.Frontend.Models.Provider;

public record CreateProviderRequest(
    [property: JsonPropertyName("providerName")] string ProviderName);

public record UpdateProviderRequest(
    [property: JsonPropertyName("providerName")] string ProviderName);