using PaymentService.Api.Data;
using PaymentService.Api.Model;
using PaymentService.Api.Repository;
using PaymentService.Tests.Fakes;

namespace PaymentService.Tests.Repository;

public class PaymentPlanRepositoryTests
{
    private readonly PaymentDbContext context;
    private readonly PaymentPlanRepository repository;

    public PaymentPlanRepositoryTests()
    {
        context = TestDb.Create();
        repository = new PaymentPlanRepository(context);
    }

    [Fact(DisplayName = "PAY_R01 Zero: an empty database has no payment plans")]
    public void GetAll_EmptyDatabase_ReturnsNothing()
    {
        Assert.Empty(repository.GetAllPaymentPlans());
    }

    [Fact(DisplayName = "PAY_R02 One: adding a payment plan gives it an id")]
    public async Task Add_OnePlan_GetsId()
    {
        PaymentPlan created = await repository.AddPaymentPlanAsync(new PaymentPlan { ProjectId = 1, BudgetWithoutTax = 1000m });

        Assert.True(created.Id > 0);
    }

    [Fact(DisplayName = "PAY_R03 One: a saved payment plan can be found by id")]
    public async Task Get_SavedPlan_ReturnsIt()
    {
        PaymentPlan created = await repository.AddPaymentPlanAsync(new PaymentPlan { ProjectId = 1, BudgetWithoutTax = 1000m });

        PaymentPlan found = await repository.GetPaymentPlanAsync(created.Id);

        Assert.Equal(1000m, found.BudgetWithoutTax);
    }

    [Fact(DisplayName = "PAY_R04 Many: all saved payment plans are returned")]
    public async Task GetAll_ThreePlans_ReturnsThree()
    {
        await repository.AddPaymentPlanAsync(new PaymentPlan { ProjectId = 1 });
        await repository.AddPaymentPlanAsync(new PaymentPlan { ProjectId = 2 });
        await repository.AddPaymentPlanAsync(new PaymentPlan { ProjectId = 3 });

        Assert.Equal(3, repository.GetAllPaymentPlans().Count());
    }

    [Fact(DisplayName = "PAY_R05 Interface: updating a payment plan saves the new budget")]
    public async Task Update_ExistingPlan_SavesChanges()
    {
        PaymentPlan created = await repository.AddPaymentPlanAsync(new PaymentPlan { ProjectId = 1, BudgetWithoutTax = 1000m });
        created.BudgetWithoutTax = 5000m;

        await repository.UpdatePaymentPlanAsync(created);

        Assert.Equal(5000m, (await repository.GetPaymentPlanAsync(created.Id)).BudgetWithoutTax);
    }

    [Fact(DisplayName = "PAY_R06 Interface: a deleted payment plan is gone")]
    public async Task Delete_ExistingPlan_RemovesIt()
    {
        PaymentPlan created = await repository.AddPaymentPlanAsync(new PaymentPlan { ProjectId = 1 });

        await repository.DeletePaymentPlanAsync(created.Id);

        Assert.Empty(repository.GetAllPaymentPlans());
    }

    [Fact(DisplayName = "PAY_R07 Exceptions: getting an unknown payment plan throws")]
    public async Task Get_UnknownId_Throws()
    {
        await Assert.ThrowsAsync<InvalidOperationException>(() => repository.GetPaymentPlanAsync(99));
    }

    [Fact(DisplayName = "PAY_R08 Exceptions: updating an unknown payment plan throws")]
    public async Task Update_UnknownId_Throws()
    {
        await Assert.ThrowsAsync<InvalidOperationException>(
            () => repository.UpdatePaymentPlanAsync(new PaymentPlan { Id = 99, ProjectId = 1 }));
    }

    [Fact(DisplayName = "PAY_R09 Exceptions: deleting an unknown payment plan throws")]
    public async Task Delete_UnknownId_Throws()
    {
        await Assert.ThrowsAsync<InvalidOperationException>(() => repository.DeletePaymentPlanAsync(99));
    }
}
