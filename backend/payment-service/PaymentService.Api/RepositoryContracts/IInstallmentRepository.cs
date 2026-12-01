using PaymentService.Api.Model;

namespace PaymentService.Api.RepositoryContracts;

public interface IInstallmentRepository
{
    Task<Installment> AddInstallmentAsync(Installment installment);
    Task UpdateInstallmentAsync(Installment installment);
    Task DeleteInstallmentAsync(long installmentId);
    Task<Installment> GetInstallmentAsync(long installmentId);
    IQueryable<Installment> GetAllInstallments();
}