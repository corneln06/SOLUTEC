using Solutec.Frontend.Models;
using Solutec.Frontend.Models.Workflow;

namespace Solutec.Frontend.Services.Workflows;

public interface IItemService
{
    Task<List<ItemDto>> GetAllAsync();
    Task AddAsync(CreateItemDto request);
    Task UpdateAsync(long id, CreateItemDto request);
    Task DeleteAsync(long id);
}