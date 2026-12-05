using Solutec.Frontend.Models.Step;
using Solutec.Frontend.Models.Workflow;

namespace Solutec.Frontend.Services.Step;

public interface IStepService
{
    Task<List<StepDto>> GetAllAsync();
    Task<StepDto> AddAsync(CreateStepDto request);
    Task UpdateAsync(long id, UpdateStepDto request);
    Task DeleteAsync(long id);
    Task<List<StageStatus>> GetStagesWhereRoleIsIncluded(Role role);
}