using Solutec.Frontend.Models;
using Solutec.Frontend.Models.Installments;
using Solutec.Frontend.Models.PaymentPlan;

namespace Solutec.Frontend.Services;

public interface IPaymentService
{
    Task<List<PaymentPlanOverviewDto>> GetOverviewAsync();
    Task<List<InstallmentDto>> GetInstallmentsAsync(long paymentPlanId);
    Task<InstallmentDto> AddInstallmentAsync(CreateInstallmentRequest request);
    Task UpdateInstallmentAsync(long installmentId, UpdateInstallmentRequest request);
    Task CreatePaymentPlanAsync(CreatePaymentPlanRequest request);
    Task DeleteInstallmentAsync(long installmentId);
    Task UpdatePaymentPlanAsync(long paymentPlanId, UpdatePaymentPlanRequest request);
    Task <decimal> GetProjectBudgetAsync(long projectId);
}