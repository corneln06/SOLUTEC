using Solutec.Frontend.Models.Project;

namespace Solutec.Frontend.Services.Project;

public interface IProjectService
{
    Task<List<ProjectDto>> GetAllAsync();
    Task AddAsync(CreateProjectRequest request);
}