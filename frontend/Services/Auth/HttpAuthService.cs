using System.Net;
using Solutec.Frontend.Models;
using Solutec.Frontend.Models.Login;

namespace Solutec.Frontend.Services.Auth;

public class HttpAuthService : IAuthService
{
    private const string LoginUrl = "api/v1/auth/login";

    private readonly HttpClient http;

    public HttpAuthService(HttpClient http)
    {
        this.http = http;
    }

    public async Task<LoginResponse> LoginAsync(LoginRequest request)
    {
        var response = await SendAsync(() => http.PostAsJsonAsync(LoginUrl, request));

        if (response.StatusCode == HttpStatusCode.Unauthorized)
            throw new AuthException("Wrong username or password.");

        if (!response.IsSuccessStatusCode)
            throw new AuthException("Something went wrong. Try again later.");

        // Backend returns the whole User; we only read userName and role, the rest is ignored
        var user = await response.Content.ReadFromJsonAsync<LoginResponse>();
        if (user is null)
            throw new AuthException("The server sent an invalid response.");

        return user;
    }


    // Runs the request; turns "server is down" into a friendly message instead of a crash
    private static async Task<HttpResponseMessage> SendAsync(Func<Task<HttpResponseMessage>> request)
    {
        try
        {
            return await request();
        }
        catch (HttpRequestException)
        {
            throw new AuthException("Can't reach the server. Try again in a moment.");
        }
    }
}