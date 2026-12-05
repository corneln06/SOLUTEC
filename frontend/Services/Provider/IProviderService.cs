using Solutec.Frontend.Models.Provider;

namespace Solutec.Frontend.Services.Provider;

public interface IProviderService
{
    Task<List<ProviderDto>> GetAllAsync();
    Task AddAsync(CreateProviderRequest request);
    Task UpdateAsync(string providernName, UpdateProviderRequest request);
    Task DeleteAsync(string providerName);
}