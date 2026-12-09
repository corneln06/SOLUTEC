using System.Net.Http.Json;
using System.Text.Json;
using Solutec.Frontend.Models.Location;

namespace Solutec.Frontend.Services;

public class HttpLocationService : ILocationService
{
    private const string Url = "/api/v1/location";
    private readonly HttpClient http;

    public HttpLocationService(HttpClient http)
    {
        this.http = http;
    }

    public async Task<List<LocationDto>> GetAllAsync()
    {
        var response = await SendAsync(() => http.GetAsync(Url));
        await EnsureSuccessAsync(response);
        return await response.Content.ReadFromJsonAsync<List<LocationDto>>() ?? new();
    }

    public async Task AddAsync(CreateLocationRequest request)
    {
        var response = await SendAsync(() => http.PostAsJsonAsync(Url, request));
        await EnsureSuccessAsync(response);
    }

    public async Task UpdateAsync(string locationName, UpdateLocationRequest request)
    {
        var response = await SendAsync(() =>
            http.PutAsJsonAsync($"{Url}/{Uri.EscapeDataString(locationName)}", request));
        await EnsureSuccessAsync(response);
    }
    
    public async Task DeleteAsync(string locationName)
    {
        var response = await SendAsync(() => http.DeleteAsync($"{Url}/{locationName}"));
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