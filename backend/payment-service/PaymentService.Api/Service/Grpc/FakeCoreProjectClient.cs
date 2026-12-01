using PaymentService.Api.Grpc;
using PaymentService.Api.Service.Grpc;

namespace PaymentService.Api.Service;

public class FakeCoreProjectClient : ICoreProjectClient
{
    public Task<ProjectSummary?> GetProjectAsync(long projectId)
    {
        return Task.FromResult<ProjectSummary?>(new ProjectSummary
        {
            Id = projectId,
            Name = $"Project {projectId}",
            ClientName = "Test Client"
        });
    }

    public async Task<IReadOnlyList<ProjectSummary>> GetProjectsAsync(IEnumerable<long> projectIds)
    {
        List<ProjectSummary> result = new();
        foreach (long id in projectIds)
            result.Add((await GetProjectAsync(id))!);
        return result;
    }
}