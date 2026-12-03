using Solutec.Frontend.Models.Step;

namespace Solutec.Frontend.Services.Step;

public interface IStepService
{
    Task<List<StepDto>> GetAllAsync();
    Task<StepDto> AddAsync(CreateStepDto request);
    Task UpdateAsync(long id, UpdateStepDto request);
    Task DeleteAsync(long id);
}