using PaymentService.Api.Model;

namespace PaymentService.Api.RepositoryContracts;

public interface IInvoiceRepository
{
    Task<Invoice> AddInvoiceAsync(Invoice invoice);
    Task UpdateInvoiceAsync(Invoice invoice);
    Task DeleteInvoiceAsync(long invoiceId);
    Task<Invoice> GetInvoiceAsync(long invoiceId);
    IQueryable<Invoice> GetAllInvoices();
}