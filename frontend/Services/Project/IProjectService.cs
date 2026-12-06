using Solutec.Frontend.Models.Project;

namespace Solutec.Frontend.Services.Project;

public interface IProjectService
{
    Task<List<ProjectDto>> GetAllAsync();
    Task<ProjectDetailsDto> GetByIdAsync(long id);
    Task AddAsync(CreateProjectRequest request);
    Task UpdateAsync(long id, UpdateProjectRequest request);
}