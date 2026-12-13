using Solutec.Frontend.Models.Project;

namespace Solutec.Frontend.Services.Project;

public interface IProjectService
{
    Task<List<ProjectDto>> GetAllAsync();
    Task<ProjectDetailsDto> GetByIdAsync(long id);
    Task<ProjectCreatedDto> AddAsync(CreateProjectRequest request);
    Task AddItemAsync(long projectId, CreateProjectItemRequest request);
    Task UpdateAsync(long id, UpdateProjectRequest request);
    Task<ProjectDetailsDto> CompleteStepAsync(long projectId, long stepId, long employeeId);
    Task<ProjectDetailsDto> UpdateStepAsync(long projectId, long stepId, UpdateProjectStepRequest request);
    Task<ProjectDetailsDto> UpdateItemAsync(long projectId, long projectItemId, UpdateProjectItemRequest request);

    Task NextStepAsync(long id, long? employeeId);
    Task PreviousStepAsync(long id);
   
}