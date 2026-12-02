using PaymentService.Api.Data;
using PaymentService.Api.Model;
using PaymentService.Api.Repository;
using PaymentService.Tests.Fakes;

namespace PaymentService.Tests.Repository;

public class InstallmentRepositoryTests
{
    private readonly PaymentDbContext context;
    private readonly InstallmentRepository repository;

    public InstallmentRepositoryTests()
    {
        context = TestDb.Create();
        repository = new InstallmentRepository(context);
    }

    private static Installment NewInstallment(long planId, decimal amount)
    {
        return new Installment
        {
            PaymentPlanId = planId,
            Method = "Bank transfer",
            Amount = amount,
            DueDate = new DateOnly(2027, 1, 1)
        };
    }

    [Fact(DisplayName = "INS_R01 Zero: an empty database has no installments")]
    public void GetAll_EmptyDatabase_ReturnsNothing()
    {
        Assert.Empty(repository.GetAllInstallments());
    }

    [Fact(DisplayName = "INS_R02 One: a saved installment can be found by id")]
    public async Task Add_ThenGet_ReturnsIt()
    {
        Installment created = await repository.AddInstallmentAsync(NewInstallment(1, 500m));

        Installment found = await repository.GetInstallmentAsync(created.Id);

        Assert.Equal(500m, found.Amount);
        Assert.False(found.IsPaid);
    }

    [Fact(DisplayName = "INS_R03 Many: all installments of a plan are returned")]
    public async Task GetAll_ManyInstallments_ReturnsAll()
    {
        await repository.AddInstallmentAsync(NewInstallment(1, 100m));
        await repository.AddInstallmentAsync(NewInstallment(1, 200m));
        await repository.AddInstallmentAsync(NewInstallment(2, 300m));

        Assert.Equal(2, repository.GetAllInstallments().Count(i => i.PaymentPlanId == 1));
    }

    [Fact(DisplayName = "INS_R04 Interface: marking an installment as paid is saved")]
    public async Task Update_MarkAsPaid_SavesIt()
    {
        Installment created = await repository.AddInstallmentAsync(NewInstallment(1, 500m));
        created.IsPaid = true;
        created.PaidDate = new DateOnly(2026, 12, 1);

        await repository.UpdateInstallmentAsync(created);

        Installment found = await repository.GetInstallmentAsync(created.Id);
        Assert.True(found.IsPaid);
        Assert.Equal(new DateOnly(2026, 12, 1), found.PaidDate);
    }

    [Fact(DisplayName = "INS_R05 Interface: a deleted installment is gone")]
    public async Task Delete_Existing_RemovesIt()
    {
        Installment created = await repository.AddInstallmentAsync(NewInstallment(1, 500m));

        await repository.DeleteInstallmentAsync(created.Id);

        Assert.Empty(repository.GetAllInstallments());
    }

    [Fact(DisplayName = "INS_R06 Exceptions: getting an unknown installment throws")]
    public async Task Get_UnknownId_Throws()
    {
        await Assert.ThrowsAsync<InvalidOperationException>(() => repository.GetInstallmentAsync(99));
    }

    [Fact(DisplayName = "INS_R07 Exceptions: deleting an unknown installment throws")]
    public async Task Delete_UnknownId_Throws()
    {
        await Assert.ThrowsAsync<InvalidOperationException>(() => repository.DeleteInstallmentAsync(99));
    }
}
