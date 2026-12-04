using PaymentService.Api.Grpc;
using PaymentService.Api.Service;

namespace PaymentService.Tests.Grpc;

public class FakeCoreProjectClientTests
{
    private readonly FakeCoreProjectClient client = new();

    [Fact(DisplayName = "GRPC_C01 Zero: asking for no projects returns an empty list")]
    public async Task GetProjects_NoIds_ReturnsEmpty()
    {
        IReadOnlyList<ProjectSummary> projects = await client.GetProjectsAsync(new List<long>());

        Assert.Empty(projects);
    }

    [Fact(DisplayName = "GRPC_C02 One: asking for one project returns it with the same id")]
    public async Task GetProject_OneId_ReturnsProject()
    {
        ProjectSummary? project = await client.GetProjectAsync(5);

        Assert.NotNull(project);
        Assert.Equal(5, project.Id);
    }

    [Fact(DisplayName = "GRPC_C03 Many: asking for three projects returns three")]
    public async Task GetProjects_ThreeIds_ReturnsThree()
    {
        IReadOnlyList<ProjectSummary> projects = await client.GetProjectsAsync(new List<long> { 1, 2, 3 });

        Assert.Equal(new long[] { 1, 2, 3 }, projects.Select(p => p.Id));
    }
}
