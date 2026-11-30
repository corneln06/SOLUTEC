using PaymentService.Api.DTOs.Installment;
using PaymentService.Api.Model;

namespace PaymentService.Api.Service;

public interface IInstallmentService
{
    public Task<InstallmentDto> AddInstallmentAsync(CreateInstallmentDto installment);
    public Task<InstallmentDto> UpdateInstallmentAsync(long installmentId, UpdateInstallmentDto updateInstallmentDto);
    public Task DeleteInstallmentAsync(long installmentId);
    public Task<InstallmentDto> GetInstallmentAsync(long installmentId);
    public Task<IEnumerable<InstallmentDto>> GetInstallmentsAsync(long installmentId);
    
}