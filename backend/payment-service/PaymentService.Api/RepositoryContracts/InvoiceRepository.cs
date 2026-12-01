using Microsoft.EntityFrameworkCore;
using PaymentService.Api.Data;
using PaymentService.Api.Model;
using PaymentService.Api.RepositoryContracts;

namespace PaymentService.Api.Repository;

public class InvoiceRepository : IInvoiceRepository
{
    private readonly PaymentDbContext context;

    public InvoiceRepository(PaymentDbContext context)
    {
        this.context = context;
    }

    public async Task<Invoice> AddInvoiceAsync(Invoice invoice)
    {
        await context.Invoices.AddAsync(invoice);
        await context.SaveChangesAsync();
        return invoice;
    }

    public async Task UpdateInvoiceAsync(Invoice invoice)
    {
        bool exists = await context.Invoices.AnyAsync(i => i.Id == invoice.Id);
        if (!exists)
            throw new InvalidOperationException($"Invoice with id {invoice.Id} not found.");

        context.Invoices.Update(invoice);
        await context.SaveChangesAsync();
    }

    public async Task DeleteInvoiceAsync(long invoiceId)
    {
        Invoice existing = await GetInvoiceAsync(invoiceId);
        context.Invoices.Remove(existing);
        await context.SaveChangesAsync();
    }

    public async Task<Invoice> GetInvoiceAsync(long invoiceId)
    {
        return await context.Invoices.FindAsync(invoiceId)
               ?? throw new InvalidOperationException($"Invoice with id {invoiceId} not found.");
    }

    public IQueryable<Invoice> GetAllInvoices()
    {
        return context.Invoices.AsQueryable();
    }
}