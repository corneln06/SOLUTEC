using Solutec.Frontend.Models.Project;

namespace Solutec.Frontend.Services.Project;

public interface IProjectService
{
    Task<List<ProjectDto>> GetAllAsync();
    Task<ProjectDetailsDto> GetByIdAsync(long id);
    // Task AddAsync(CreateProjectDto request);
    // Task UpdateAsync(long id, UpdateProjectDto request);
    // Task DeleteAsync(long id);
}