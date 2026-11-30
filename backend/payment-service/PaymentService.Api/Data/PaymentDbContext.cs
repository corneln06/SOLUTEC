using Microsoft.EntityFrameworkCore;
using PaymentService.Api.Model;

namespace PaymentService.Api.Data;

public class PaymentDbContext : DbContext
{
    public PaymentDbContext(DbContextOptions<PaymentDbContext> options) : base(options) {}
    
    public DbSet<Invoice> Invoices => Set<Invoice>();
    public DbSet<Installment> Installments => Set<Installment>();
    public DbSet<PaymentPlan> PaymentPlans => Set<PaymentPlan>();
}