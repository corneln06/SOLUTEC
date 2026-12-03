using Solutec.Frontend.Models;
using Solutec.Frontend.Models.Employee;

namespace Solutec.Frontend.Services;

public interface IEmployeeService
{
    Task<List<EmployeeDto>> GetAllAsync();
    Task AddAsync(EmployeeRequest request);
    Task UpdateAsync(long id, EmployeeRequest request);
    Task DeleteAsync(long id);
}