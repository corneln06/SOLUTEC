using Solutec.Frontend.Models.Project;

namespace Solutec.Frontend.Services.Project;

public interface IProjectService
{
    Task<List<ProjectDto>> GetAllAsync();
    Task<ProjectDetailsDto> GetByIdAsync(long id);
    Task<ProjectCreatedDto> AddAsync(CreateProjectRequest request);
    Task AddItemAsync(long projectId, CreateProjectItemRequest request);
    Task UpdateAsync(long id, UpdateProjectRequest request);
    
}