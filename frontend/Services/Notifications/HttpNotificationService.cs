using System.Net.Http.Json;
using Solutec.Frontend.Models.Notifications;

namespace Solutec.Frontend.Services.Notifications;

public class HttpNotificationService : INotificationService
{
    private const string Url = "api/v1/notifications";
    private readonly HttpClient http;

    public HttpNotificationService(HttpClient http)
    {
        this.http = http;
    }

    public async Task<List<NotificationDto>> GetForRoleAsync(string role)
    {
        var response = await SendAsync(() => http.GetAsync($"{Url}?role={Uri.EscapeDataString(role)}"));
        return await response.Content.ReadFromJsonAsync<List<NotificationDto>>() ?? new();
    }

    public async Task MarkAsReadAsync(long id)
    {
        await SendAsync(() => http.PutAsync($"{Url}/{id}/read", null));
    }

    private static async Task<HttpResponseMessage> SendAsync(Func<Task<HttpResponseMessage>> send)
    {
        HttpResponseMessage response;
        try
        {
            response = await send();
        }
        catch (HttpRequestException)
        {
            throw new ApiException("Could not reach the notification service.");
        }

        if (!response.IsSuccessStatusCode)
            throw new ApiException($"Request failed ({(int)response.StatusCode}).");

        return response;
    }
    public async Task<List<NotificationDto>> GetForRoleAsync(string role, long? userId)
    {
        var url = $"{Url}?role={Uri.EscapeDataString(role)}";
        if (userId is not null) url += $"&userId={userId}";

        var response = await SendAsync(() => http.GetAsync(url));
        return await response.Content.ReadFromJsonAsync<List<NotificationDto>>() ?? new();
    }
}