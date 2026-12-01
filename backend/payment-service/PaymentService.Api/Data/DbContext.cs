using Microsoft.EntityFrameworkCore;
using PaymentService.Api.Model;

namespace PaymentService.Api.Data;

public class PaymentDbContext : DbContext
{
    public PaymentDbContext(DbContextOptions<PaymentDbContext> options) : base(options)
    {
    }

    public DbSet<Installment> Installments => Set<Installment>();
    public DbSet<Invoice> Invoices => Set<Invoice>();
    public DbSet<PaymentPlan> PaymentPlans => Set<PaymentPlan>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.Entity<Installment>(e =>
        {
            e.ToTable("installments");
            e.HasKey(i => i.Id);
            e.Property(i => i.Amount).HasPrecision(18, 2);
            e.Property(i => i.InterestAmount).HasPrecision(18, 2);
        });

        modelBuilder.Entity<PaymentPlan>(e =>
        {
            e.HasKey(p => p.Id);
            e.Property(p => p.BudgetWithoutTax).HasPrecision(18, 2);
            e.Property(p => p.TaxRate).HasPrecision(5, 4);
            e.Ignore(p => p.Budget);
            e.HasMany(p => p.Installments)
                .WithOne(i => i.PaymentPlan)
                .HasForeignKey(i => i.PaymentPlanId)
                .OnDelete(DeleteBehavior.Cascade);
        });
        modelBuilder.Entity<Invoice>(e =>
        {
            e.HasKey(i => i.Id);
            e.HasOne(i => i.Installment)
                .WithOne()
                .HasForeignKey<Invoice>(i => i.InstallmentId)
                .OnDelete(DeleteBehavior.Cascade);
            e.HasIndex(i => i.InstallmentId).IsUnique();
        });
    }
}