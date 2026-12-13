using System.Text.Json;
using Solutec.Frontend.Models.Project;

namespace Solutec.Frontend.Services.Project;

public class HttpProjectService : IProjectService
{
    private const string Url = "api/v1/projects";
    private readonly HttpClient http;

    public HttpProjectService(HttpClient http)
    {
        this.http = http;
    }

    public async Task<List<ProjectDto>> GetAllAsync()
    {
        var response = await SendAsync(() => http.GetAsync(Url));
        await EnsureSuccessAsync(response);
        return await response.Content.ReadFromJsonAsync<List<ProjectDto>>() ?? new();
    }

    public async Task<ProjectDetailsDto> GetByIdAsync(long id)
    {
        var response = await SendAsync(() => http.GetAsync($"{Url}/{id}"));
        await EnsureSuccessAsync(response);
        return (await response.Content.ReadFromJsonAsync<ProjectDetailsDto>())!;
    }

    public async Task<ProjectCreatedDto> AddAsync(CreateProjectRequest request)
    {
        var response = await SendAsync(() => http.PostAsJsonAsync(Url, request));
        await EnsureSuccessAsync(response);
        return await response.Content.ReadFromJsonAsync<ProjectCreatedDto>()
               ?? throw new ApiException("The project could not be created. Please try again.");
    }

    public async Task AddItemAsync(long projectId, CreateProjectItemRequest request)
    {
        var response = await SendAsync(() => http.PostAsJsonAsync($"{Url}/{projectId}/items", request));
        await EnsureSuccessAsync(response);
    }

    public async Task UpdateAsync(long id, UpdateProjectRequest request)
    {
        var response = await SendAsync(() => http.PutAsJsonAsync($"{Url}/{id}", request));
        await EnsureSuccessAsync(response);
    }
    
    public async Task<ProjectDetailsDto> CompleteStepAsync(long projectId, long stepId, long employeeId)
    {
        var response = await SendAsync(() => http.PostAsJsonAsync(
            $"{Url}/{projectId}/steps/{stepId}/complete", new CompleteStepRequest(employeeId)));
        await EnsureSuccessAsync(response);
        return (await response.Content.ReadFromJsonAsync<ProjectDetailsDto>())!;
    }
    
    public async Task<ProjectDetailsDto> UpdateStepAsync(long projectId, long stepId, UpdateProjectStepRequest request)
    {
        var response = await SendAsync(() => http.PutAsJsonAsync($"{Url}/{projectId}/steps/{stepId}", request));
        await EnsureSuccessAsync(response);
        return (await response.Content.ReadFromJsonAsync<ProjectDetailsDto>())!;
    }
    
    public async Task NextStepAsync(long id, long? employeeId)
    {
        var url = $"{Url}/{id}/next-stage";
        if (employeeId is not null) url += $"?employeeId={employeeId}";
        Console.WriteLine($"[NEXT-STAGE] url = {url}");
        var response = await SendAsync(() => http.PostAsync(url, null));
        await EnsureSuccessAsync(response);
    }
    
    public async Task PreviousStepAsync(long id)
    {
        var response = await SendAsync(() => http.PostAsync($"{Url}/{id}/previous-stage", null));
        await EnsureSuccessAsync(response);
    }

    public async Task<ProjectDetailsDto> UpdateItemAsync(long projectId, long projectItemId, UpdateProjectItemRequest request)
    {
        var response = await SendAsync(() => http.PutAsJsonAsync($"{Url}/{projectId}/items/{projectItemId}", request));
        await EnsureSuccessAsync(response);
        return (await response.Content.ReadFromJsonAsync<ProjectDetailsDto>())!;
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