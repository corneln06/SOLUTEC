using System.Net;
using System.Text;

namespace Solutec.Frontend.Tests.Fakes;

public class FakeHttpHandler : HttpMessageHandler
{
    private readonly HttpStatusCode statusCode;
    private readonly string body;
    private readonly bool serverDown;

    public HttpRequestMessage? LastRequest { get; private set; }

    private FakeHttpHandler(HttpStatusCode statusCode, string body, bool serverDown)
    {
        this.statusCode = statusCode;
        this.body = body;
        this.serverDown = serverDown;
    }

    public static FakeHttpHandler Returns(HttpStatusCode statusCode, string body = "")
    {
        return new FakeHttpHandler(statusCode, body, false);
    }

    public static FakeHttpHandler ServerDown()
    {
        return new FakeHttpHandler(HttpStatusCode.OK, "", true);
    }

    public HttpClient CreateClient()
    {
        return new HttpClient(this) { BaseAddress = new Uri("http://localhost:8081/") };
    }

    protected override Task<HttpResponseMessage> SendAsync(HttpRequestMessage request, CancellationToken cancellationToken)
    {
        LastRequest = request;
        if (serverDown)
            throw new HttpRequestException("Connection refused");

        return Task.FromResult(new HttpResponseMessage(statusCode)
        {
            Content = new StringContent(body, Encoding.UTF8, "application/json")
        });
    }
}
