using System.Text.Json;
using Solutec.Frontend.Models.Provider;

namespace Solutec.Frontend.Services.Provider;

public class HttpProviderService : IProviderService
{
    
    private const string Url = "/api/v1/provider";
    private readonly HttpClient http;
    
    public HttpProviderService(HttpClient http)
    {
        this.http = http;
    }
    
    public async Task<List<ProviderDto>> GetAllAsync()
    {
        var response = await SendAsync(() => http.GetAsync(Url));
        await EnsureSuccessAsync(response);
        return await response.Content.ReadFromJsonAsync<List<ProviderDto>>() ?? new();
    }

    public async Task AddAsync(CreateProviderRequest request)
    {
        var response = await SendAsync(() => http.PostAsJsonAsync(Url, request));
        await EnsureSuccessAsync(response);
    }

    public async Task UpdateAsync(string providerName, UpdateProviderRequest request)
    {
        var response = await SendAsync(() =>
            http.PutAsJsonAsync($"{Url}/{Uri.EscapeDataString(providerName)}", request));
        await EnsureSuccessAsync(response);
    }

    public async Task DeleteAsync(string providerName)
    {
        var response = await SendAsync(() => http.DeleteAsync($"{Url}/{providerName}"));
        await EnsureSuccessAsync(response);
    }
    
    private static async Task<HttpResponseMessage> SendAsync(Func<Task<HttpResponseMessage>> request)
    {
        try
        {
            return await request();
        }
        catch (HttpRequestException)
        {
            throw new ApiException("Could not reach the server. Try again later.");
        }
        catch (TaskCanceledException)
        {
            throw new ApiException("The server did not respond in time. Try again later.");
        }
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
}