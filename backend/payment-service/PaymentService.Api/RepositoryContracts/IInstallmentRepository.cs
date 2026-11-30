using PaymentService.Api.DTOs.Installment;
using PaymentService.Api.Model;

namespace PaymentService.Api.RepositoryContracts;

public interface IInstallmentRepository
{
    Task<Installment> AddInstallmentAsync(Installment installment);
    Task UpdateInstallmentAsync(Installment installment);
    Task DeleteInstallmentAsync(int installmentId);
    Task<Installment>  GetInstallmentAsync(int installmentId);
    IQueryable<Installment> GetAllInstallmentsAsync();

}