using System.Security.Claims;
using System.Text.Json;
using Microsoft.AspNetCore.Components.Authorization;
using Microsoft.JSInterop;
using Solutec.Frontend.Models;
using Solutec.Frontend.Models.Login;
using Solutec.Frontend.Services;

namespace Solutec.Frontend.Auth;

public class SimpleAuthProvider : AuthenticationStateProvider
{
    private readonly IAuthService authService;
    private readonly IJSRuntime jsRuntime;

    public SimpleAuthProvider(IAuthService authService, IJSRuntime jsRuntime)
    {
        this.authService = authService;
        this.jsRuntime = jsRuntime;
    }

    public async Task LoginAsync(LoginRequest request)
    {
        LoginResponse user = await authService.LoginAsync(request); // throws AuthException on failure
        await jsRuntime.InvokeVoidAsync("sessionStorage.setItem", "currentUser", JsonSerializer.Serialize(user));
        NotifyAuthenticationStateChanged(Task.FromResult(new AuthenticationState(CreateClaimsPrincipal(user))));
    }

    public async Task LogoutAsync()
    {
        await jsRuntime.InvokeVoidAsync("sessionStorage.setItem", "currentUser", "");
        NotifyAuthenticationStateChanged(Task.FromResult(new AuthenticationState(new ClaimsPrincipal())));
    }

    public override async Task<AuthenticationState> GetAuthenticationStateAsync()
    {
        string? userAsJson;
        try
        {
            userAsJson = await jsRuntime.InvokeAsync<string>("sessionStorage.getItem", "currentUser");
        }
        catch (InvalidOperationException)
        {
            // happens while the page is pre-rendering, before JavaScript is available
            return new AuthenticationState(new ClaimsPrincipal());
        }

        if (string.IsNullOrEmpty(userAsJson))
            return new AuthenticationState(new ClaimsPrincipal());

        LoginResponse user = JsonSerializer.Deserialize<LoginResponse>(userAsJson)!;
        return new AuthenticationState(CreateClaimsPrincipal(user));
    }

    private static ClaimsPrincipal CreateClaimsPrincipal(LoginResponse user)
    {
        var claims = new List<Claim>
        {
            new(ClaimTypes.Name, user.UserName),
            new("Id", user.Id.ToString()),
            new(ClaimTypes.Role, user.Role) // new compared to DNP: lets us use Roles="ADMIN"
        };
        return new ClaimsPrincipal(new ClaimsIdentity(claims, "apiauth"));
    }
}