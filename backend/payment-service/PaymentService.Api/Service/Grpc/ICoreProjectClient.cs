using PaymentService.Api.Grpc;

namespace PaymentService.Api.Service.Grpc;

public interface ICoreProjectClient
{
    Task<ProjectSummary?> GetProjectAsync(long projectId);
    Task<IReadOnlyList<ProjectSummary>> GetProjectsAsync(IEnumerable<long> projectIds);
}