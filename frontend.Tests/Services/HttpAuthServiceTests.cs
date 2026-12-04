using System.Net;
using Solutec.Frontend.Models;
using Solutec.Frontend.Services;
using Solutec.Frontend.Tests.Fakes;
using Solutec.Frontend.Models.Login;
using Solutec.Frontend.Services.Auth;

namespace Solutec.Frontend.Tests.Services;

public class HttpAuthServiceTests
{
    private static readonly LoginRequest Admin = new() { UserName = "admin", Password = "admin123" };

    [Fact(DisplayName = "FE_AUTH01 One: a correct login returns the user with their role")]
    public async Task Login_Correct_ReturnsUser()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.OK,
            "{\"id\":1,\"userName\":\"admin\",\"role\":\"ADMIN\",\"responsibleFor\":[\"PLANNING_AND_BUDGET\"]}");

        LoginResponse user = await new HttpAuthService(handler.CreateClient()).LoginAsync(Admin);

        Assert.Equal("admin", user.UserName);
        Assert.Equal("ADMIN", user.Role);
    }

    [Fact(DisplayName = "FE_AUTH02 Interface: login sends POST to api/v1/auth/login")]
    public async Task Login_SendsPostToLoginUrl()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.OK,
            "{\"id\":1,\"userName\":\"admin\",\"role\":\"ADMIN\",\"responsibleFor\":[]}");

        await new HttpAuthService(handler.CreateClient()).LoginAsync(Admin);

        Assert.Equal(HttpMethod.Post, handler.LastRequest!.Method);
        Assert.Equal("/api/v1/auth/login", handler.LastRequest.RequestUri!.AbsolutePath);
    }

    [Fact(DisplayName = "FE_AUTH03 Exceptions: a wrong password shows 'Wrong username or password.'")]
    public async Task Login_Unauthorized_ShowsWrongPassword()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.Unauthorized);

        AuthException error = await Assert.ThrowsAsync<AuthException>(
            () => new HttpAuthService(handler.CreateClient()).LoginAsync(Admin));

        Assert.Equal("Wrong username or password.", error.Message);
    }

    [Fact(DisplayName = "FE_AUTH04 Exceptions: a server error shows a general message")]
    public async Task Login_ServerError_ShowsGeneralMessage()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.InternalServerError);

        AuthException error = await Assert.ThrowsAsync<AuthException>(
            () => new HttpAuthService(handler.CreateClient()).LoginAsync(Admin));

        Assert.Equal("Something went wrong. Try again later.", error.Message);
    }

    [Fact(DisplayName = "FE_AUTH05 Exceptions: when the server is down the user gets a friendly message")]
    public async Task Login_ServerDown_ShowsFriendlyMessage()
    {
        FakeHttpHandler handler = FakeHttpHandler.ServerDown();

        AuthException error = await Assert.ThrowsAsync<AuthException>(
            () => new HttpAuthService(handler.CreateClient()).LoginAsync(Admin));

        Assert.Equal("Can't reach the server. Try again in a moment.", error.Message);
    }
}
