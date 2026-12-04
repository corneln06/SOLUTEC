using Solutec.Frontend.Models.Project;

namespace Solutec.Frontend.Services.Project;

public interface IProjectService
{
    Task AddAsync(CreateProjectRequest request);
}