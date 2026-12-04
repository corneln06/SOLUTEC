using Grpc.Core;
using PaymentService.Api.Grpc;
using PaymentService.Api.Service.Grpc;

namespace PaymentService.Api.Service;

public class GrpcCoreProjectClient : ICoreProjectClient
{
    private readonly ProjectService.ProjectServiceClient client;

    public GrpcCoreProjectClient(ProjectService.ProjectServiceClient client)
    {
        this.client = client;
    }

    public async Task<ProjectSummary?> GetProjectAsync(long projectId)
    {
        try
        {
            return await client.GetProjectAsync(new GetProjectRequest { ProjectId = projectId });
        }
        catch (RpcException e) when (e.StatusCode == StatusCode.NotFound)
        {
            return null;
        }
    }

    public async Task<IReadOnlyList<ProjectSummary>> GetProjectsAsync(IEnumerable<long> projectIds)
    {
        GetProjectsRequest request = new();
        request.ProjectIds.AddRange(projectIds);

        GetProjectsResponse response = await client.GetProjectsAsync(request);
        return response.Projects.ToList();
    }
}