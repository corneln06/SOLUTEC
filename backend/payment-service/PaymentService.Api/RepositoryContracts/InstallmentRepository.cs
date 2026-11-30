using Microsoft.EntityFrameworkCore;
using PaymentService.Api.Data;
using PaymentService.Api.Model;
using PaymentService.Api.RepositoryContracts;

namespace PaymentService.Api.Repository;

public class InstallmentRepository : IInstallmentRepository
{
    private readonly PaymentDbContext context;

    public InstallmentRepository(PaymentDbContext context)
    {
        this.context = context;
    }

    public async Task<Installment> AddInstallmentAsync(Installment installment)
    {
        await context.Installments.AddAsync(installment);
        await context.SaveChangesAsync();
        return installment;
    }

    public async Task UpdateInstallmentAsync(Installment installment)
    {
        bool exists = await context.Installments.AnyAsync(i => i.Id == installment.Id);
        if (!exists)
            throw new InvalidOperationException($"Installment with id {installment.Id} not found.");

        context.Installments.Update(installment);
        await context.SaveChangesAsync();
    }

    public async Task DeleteInstallmentAsync(int installmentId)
    {
        Installment existing = await GetInstallmentAsync(installmentId);
        context.Installments.Remove(existing);
        await context.SaveChangesAsync();
    }

    public async Task<Installment> GetInstallmentAsync(int installmentId)
    {
        return await context.Installments.FindAsync(installmentId)
               ?? throw new InvalidOperationException($"Installment with id {installmentId} not found.");
    }

    public IQueryable<Installment> GetAllInstallmentsAsync()
    {
        return context.Installments.AsQueryable();
    }
}