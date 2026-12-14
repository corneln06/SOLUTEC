using Microsoft.EntityFrameworkCore;
using PaymentService.Api.Data;
using PaymentService.Api.Model;
using PaymentService.Api.RepositoryContracts;

namespace PaymentService.Api.Repository;

public class PaymentPlanRepository : IPaymentPlanRepository
{
    private readonly PaymentDbContext context;

    public PaymentPlanRepository(PaymentDbContext context)
    {
        this.context = context;
    }

    public async Task<PaymentPlan> AddPaymentPlanAsync(PaymentPlan paymentPlan)
    {
        await context.PaymentPlans.AddAsync(paymentPlan);
        await context.SaveChangesAsync();
        return paymentPlan;
    }

    public async Task UpdatePaymentPlanAsync(PaymentPlan paymentPlan)
    {
        bool exists = await context.PaymentPlans.AnyAsync(p => p.Id == paymentPlan.Id);
        if (!exists)
            throw new InvalidOperationException($"Payment plan with id {paymentPlan.Id} not found.");

        context.PaymentPlans.Update(paymentPlan);
        await context.SaveChangesAsync();
    }

    public async Task DeletePaymentPlanAsync(long paymentPlanId)
    {
        PaymentPlan existing = await GetPaymentPlanAsync(paymentPlanId);
        context.PaymentPlans.Remove(existing);
        await context.SaveChangesAsync();
    }

    public async Task<PaymentPlan> GetPaymentPlanAsync(long paymentPlanId)
    {
        return await context.PaymentPlans.FindAsync(paymentPlanId)
               ?? throw new InvalidOperationException($"Payment plan with id {paymentPlanId} not found.");
    }

  public async Task<decimal> GetBudgetByProjectIdAsync(long projectId)
  {
      PaymentPlan? paymentPlan = await context.PaymentPlans
          .FirstOrDefaultAsync(p => p.ProjectId == projectId);

      return paymentPlan?.Budget
          ?? throw new InvalidOperationException($"Payment plan with projectId {projectId} not found.");
  }

    public IQueryable<PaymentPlan> GetAllPaymentPlans()
    {
        return context.PaymentPlans.AsQueryable();
    }
}