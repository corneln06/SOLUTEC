using System.Text.Json;
using Solutec.Frontend.Models.Step;
using Solutec.Frontend.Models.Workflow;

namespace Solutec.Frontend.Services.Step;

public class HttpStepService : IStepService
{
    private const string Url = "api/v1/steps";
    private readonly HttpClient http;

    public HttpStepService(HttpClient http)
    {
        this.http = http;
    }

    public async Task<List<StepDto>> GetAllAsync()
    {
        var response = await SendAsync(() => http.GetAsync(Url));
        await EnsureSuccessAsync(response);
        return await response.Content.ReadFromJsonAsync<List<StepDto>>() ?? new();
    }

    public async Task<StepDto> AddAsync(CreateStepDto request)
    {
        var response = await SendAsync(() => http.PostAsJsonAsync(Url, request));
        await EnsureSuccessAsync(response);
        return await response.Content.ReadFromJsonAsync<StepDto>()
               ?? throw new ApiException("The server did not return the created step.");
    }

    public async Task UpdateAsync(long id, UpdateStepDto request)
    {
        var response = await SendAsync(() => http.PutAsJsonAsync($"{Url}/{id}", request));
        await EnsureSuccessAsync(response);
    }

    public async Task DeleteAsync(long id)
    {
        var response = await SendAsync(() => http.DeleteAsync($"{Url}/{id}"));
        await EnsureSuccessAsync(response);
    }

    public async Task<List<StageStatus>> GetStagesWhereRoleIsIncluded(Role role)
    {
        var response = await SendAsync(() => http.PostAsJsonAsync($"{Url}/role", role));
        await EnsureSuccessAsync(response);
        return await response.Content.ReadFromJsonAsync<List<StageStatus>>() ?? new();
    }

    private static async Task EnsureSuccessAsync(HttpResponseMessage response)
    {
        if (response.IsSuccessStatusCode) return;
        string body = await response.Content.ReadAsStringAsync();
        throw new ApiException(ReadErrorMessage(body) ?? "Something went wrong. Try again later.");
    }

    private static string? ReadErrorMessage(string body)
    {
        try
        {
            using var doc = JsonDocument.Parse(body);
            if (doc.RootElement.ValueKind != JsonValueKind.Object) return null;
            foreach (var name in new[] { "message", "detail" })
            {
                if (doc.RootElement.TryGetProperty(name, out var value)
                    && value.ValueKind == JsonValueKind.String
                    && !string.IsNullOrWhiteSpace(value.GetString()))
                    return value.GetString();
            }
        }
        catch (JsonException)
        {
        }
        return null;
    }

    private static async Task<HttpResponseMessage> SendAsync(Func<Task<HttpResponseMessage>> request)
    {
        try
        {
            return await request();
        }
        catch (HttpRequestException)
        {
            throw new ApiException("Can't reach the server. Try again in a moment.");
        }
    }
}