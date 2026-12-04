using Grpc.Core;
using PaymentService.Api.Grpc;
using PaymentService.Api.Service.Grpc;

namespace PaymentService.Tests.Fakes;

public class MissingProjectCoreClient : ICoreProjectClient
{
    public Task<ProjectSummary?> GetProjectAsync(long projectId)
    {
        return Task.FromResult<ProjectSummary?>(null);
    }

    public Task<IReadOnlyList<ProjectSummary>> GetProjectsAsync(IEnumerable<long> projectIds)
    {
        return Task.FromResult<IReadOnlyList<ProjectSummary>>(new List<ProjectSummary>());
    }
}

public class UnavailableCoreClient : ICoreProjectClient
{
    public Task<ProjectSummary?> GetProjectAsync(long projectId)
    {
        throw new RpcException(new Status(StatusCode.Unavailable, "Core service is down"));
    }

    public Task<IReadOnlyList<ProjectSummary>> GetProjectsAsync(IEnumerable<long> projectIds)
    {
        throw new RpcException(new Status(StatusCode.Unavailable, "Core service is down"));
    }
}
