using Solutec.Frontend.Models.Location;

namespace Solutec.Frontend.Services;

public interface ILocationService
{
    Task<List<LocationDto>> GetAllAsync();
    Task AddAsync(CreateLocationRequest request);
    Task UpdateAsync(string locationName, UpdateLocationRequest request);
    Task DeleteAsync(string locationName);
}