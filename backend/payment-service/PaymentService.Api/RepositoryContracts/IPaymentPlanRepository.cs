using PaymentService.Api.Model;

namespace PaymentService.Api.RepositoryContracts;

public interface IPaymentPlanRepository
{
    Task<PaymentPlan> AddPaymentPlanAsync(PaymentPlan paymentPlan);
    Task UpdatePaymentPlanAsync(PaymentPlan paymentPlan);
    Task DeletePaymentPlanAsync(long paymentPlanId);
    Task<PaymentPlan> GetPaymentPlanAsync(long paymentPlanId);
    IQueryable<PaymentPlan> GetAllPaymentPlans();
    Task<decimal> GetBudgetByProjectIdAsync(long projectId);
}