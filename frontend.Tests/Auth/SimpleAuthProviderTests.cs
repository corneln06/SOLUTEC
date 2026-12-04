using System.Security.Claims;
using Microsoft.AspNetCore.Components.Authorization;
using Solutec.Frontend.Auth;
using Solutec.Frontend.Models;
using Solutec.Frontend.Services;
using Solutec.Frontend.Tests.Fakes;
using Solutec.Frontend.Models.Login;

namespace Solutec.Frontend.Tests.Auth;

public class SimpleAuthProviderTests
{
    private class FakeAuthService : IAuthService
    {
        public Task<LoginResponse> LoginAsync(LoginRequest request)
        {
            if (request.Password != "admin123")
                throw new AuthException("Wrong username or password.");

            return Task.FromResult(new LoginResponse(1, request.UserName, "ADMIN", new List<string>()));
        }
    }

    private readonly FakeJsRuntime jsRuntime = new();
    private readonly SimpleAuthProvider provider;

    public SimpleAuthProviderTests()
    {
        provider = new SimpleAuthProvider(new FakeAuthService(), jsRuntime);
    }

    [Fact(DisplayName = "FE_LOGIN01 Zero: nobody is logged in at the start")]
    public async Task Start_NobodyLoggedIn()
    {
        AuthenticationState state = await provider.GetAuthenticationStateAsync();

        Assert.False(state.User.Identity?.IsAuthenticated ?? false);
    }

    [Fact(DisplayName = "FE_LOGIN02 One: after login the user is logged in with their role")]
    public async Task Login_UserIsLoggedInWithRole()
    {
        await provider.LoginAsync(new LoginRequest { UserName = "admin", Password = "admin123" });

        AuthenticationState state = await provider.GetAuthenticationStateAsync();

        Assert.True(state.User.Identity!.IsAuthenticated);
        Assert.Equal("admin", state.User.Identity.Name);
        Assert.True(state.User.IsInRole("ADMIN"));
        Assert.Equal("1", state.User.FindFirst("Id")!.Value);
    }

    [Fact(DisplayName = "FE_LOGIN03 Interface: the logged-in user is saved in session storage")]
    public async Task Login_SavesUserInSessionStorage()
    {
        await provider.LoginAsync(new LoginRequest { UserName = "admin", Password = "admin123" });

        Assert.Contains("\"UserName\":\"admin\"", jsRuntime.SessionStorage["currentUser"]);
    }

    [Fact(DisplayName = "FE_LOGIN04 Interface: after logout nobody is logged in")]
    public async Task Logout_NobodyLoggedIn()
    {
        await provider.LoginAsync(new LoginRequest { UserName = "admin", Password = "admin123" });

        await provider.LogoutAsync();
        AuthenticationState state = await provider.GetAuthenticationStateAsync();

        Assert.False(state.User.Identity?.IsAuthenticated ?? false);
    }

    [Fact(DisplayName = "FE_LOGIN05 Exceptions: a wrong password does not log anybody in")]
    public async Task Login_WrongPassword_NobodyLoggedIn()
    {
        await Assert.ThrowsAsync<AuthException>(
            () => provider.LoginAsync(new LoginRequest { UserName = "admin", Password = "wrong" }));

        AuthenticationState state = await provider.GetAuthenticationStateAsync();
        Assert.False(state.User.Identity?.IsAuthenticated ?? false);
    }
}
