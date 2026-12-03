using Microsoft.AspNetCore.Mvc;
using PaymentService.Api.Controller;
using PaymentService.Api.DTOs.PaymentPlan;
using PaymentService.Api.Model;
using PaymentService.Api.Repository;
using PaymentService.Api.Service;
using PaymentService.Api.Service.Grpc;
using PaymentService.Tests.Fakes;

namespace PaymentService.Tests.Controller;

public class PaymentPlanControllerTests
{
    private readonly PaymentPlanRepository repository = new(TestDb.Create());

    private PaymentPlanController CreateController(ICoreProjectClient? coreClient = null)
    {
        return new PaymentPlanController(repository, coreClient ?? new FakeCoreProjectClient());
    }

    [Fact(DisplayName = "PAY_C01 Zero: with no payment plans the list is empty")]
    public void GetPaymentPlans_None_ReturnsEmptyList()
    {
        ActionResult<IEnumerable<PaymentPlanDto>> result = CreateController().GetPaymentPlans(null);

        OkObjectResult ok = Assert.IsType<OkObjectResult>(result.Result);
        Assert.Empty(Assert.IsAssignableFrom<IEnumerable<PaymentPlanDto>>(ok.Value));
    }

    [Fact(DisplayName = "PAY_C02 One: creating a payment plan returns 201 with the total budget")]
    public async Task Create_Valid_ReturnsCreated()
    {
        ActionResult<PaymentPlanDto> result = await CreateController()
            .CreatePaymentPlanAsync(new CreatePaymentPlanDto(1, 1000m, null));

        CreatedResult created = Assert.IsType<CreatedResult>(result.Result);
        PaymentPlanDto dto = Assert.IsType<PaymentPlanDto>(created.Value);
        Assert.Equal(1210m, dto.Budget);
    }

    [Fact(DisplayName = "PAY_C03 One: an existing payment plan is returned by id")]
    public async Task Get_Existing_ReturnsOk()
    {
        PaymentPlan saved = await repository.AddPaymentPlanAsync(new PaymentPlan { ProjectId = 1, BudgetWithoutTax = 1000m });

        ActionResult<PaymentPlanDto> result = await CreateController().GetPaymentPlanAsync(saved.Id);

        OkObjectResult ok = Assert.IsType<OkObjectResult>(result.Result);
        Assert.Equal(saved.Id, Assert.IsType<PaymentPlanDto>(ok.Value).Id);
    }

    [Fact(DisplayName = "PAY_C04 Many: filtering by project only returns that project's plans")]
    public async Task GetPaymentPlans_FilterByProject_ReturnsOnlyThatProject()
    {
        await repository.AddPaymentPlanAsync(new PaymentPlan { ProjectId = 1 });
        await repository.AddPaymentPlanAsync(new PaymentPlan { ProjectId = 1 });
        await repository.AddPaymentPlanAsync(new PaymentPlan { ProjectId = 2 });

        ActionResult<IEnumerable<PaymentPlanDto>> result = CreateController().GetPaymentPlans(1);

        OkObjectResult ok = Assert.IsType<OkObjectResult>(result.Result);
        IEnumerable<PaymentPlanDto> plans = Assert.IsAssignableFrom<IEnumerable<PaymentPlanDto>>(ok.Value);
        Assert.Equal(2, plans.Count());
        Assert.All(plans, plan => Assert.Equal(1, plan.ProjectId));
    }

    [Fact(DisplayName = "PAY_C05 Boundary: without a tax rate the default 21% is used")]
    public async Task Create_NoTaxRate_UsesDefault()
    {
        ActionResult<PaymentPlanDto> result = await CreateController()
            .CreatePaymentPlanAsync(new CreatePaymentPlanDto(1, 1000m, null));

        PaymentPlanDto dto = Assert.IsType<PaymentPlanDto>(Assert.IsType<CreatedResult>(result.Result).Value);
        Assert.Equal(0.21m, dto.TaxRate);
    }

    [Fact(DisplayName = "PAY_C06 Boundary: a tax rate of 0 is kept")]
    public async Task Create_ZeroTaxRate_IsKept()
    {
        ActionResult<PaymentPlanDto> result = await CreateController()
            .CreatePaymentPlanAsync(new CreatePaymentPlanDto(1, 1000m, 0m));

        PaymentPlanDto dto = Assert.IsType<PaymentPlanDto>(Assert.IsType<CreatedResult>(result.Result).Value);
        Assert.Equal(1000m, dto.Budget);
    }

    [Fact(DisplayName = "PAY_C07 Interface: updating a payment plan returns 204 and saves the new budget")]
    public async Task Update_Existing_ReturnsNoContent()
    {
        PaymentPlan saved = await repository.AddPaymentPlanAsync(new PaymentPlan { ProjectId = 1, BudgetWithoutTax = 1000m });

        ActionResult result = await CreateController().UpdatePaymentPlanAsync(saved.Id, new UpdatePaymentPlanDto(3000m, null));

        Assert.IsType<NoContentResult>(result);
        Assert.Equal(3000m, (await repository.GetPaymentPlanAsync(saved.Id)).BudgetWithoutTax);
    }

    [Fact(DisplayName = "PAY_C08 Interface: the project is checked in core-service over gRPC")]
    public async Task Create_ProjectDoesNotExist_ReturnsBadRequest()
    {
        ActionResult<PaymentPlanDto> result = await CreateController(new MissingProjectCoreClient())
            .CreatePaymentPlanAsync(new CreatePaymentPlanDto(99, 1000m, null));

        Assert.IsType<BadRequestObjectResult>(result.Result);
        Assert.Empty(repository.GetAllPaymentPlans());
    }

    [Fact(DisplayName = "PAY_C09 Exceptions: when core-service is down, creating gives 503")]
    public async Task Create_CoreDown_Returns503()
    {
        ActionResult<PaymentPlanDto> result = await CreateController(new UnavailableCoreClient())
            .CreatePaymentPlanAsync(new CreatePaymentPlanDto(1, 1000m, null));

        ObjectResult error = Assert.IsType<ObjectResult>(result.Result);
        Assert.Equal(503, error.StatusCode);
    }

    [Fact(DisplayName = "PAY_C10 Exceptions: an unknown payment plan gives 404")]
    public async Task Get_Unknown_ReturnsNotFound()
    {
        ActionResult<PaymentPlanDto> result = await CreateController().GetPaymentPlanAsync(99);

        Assert.IsType<NotFoundObjectResult>(result.Result);
    }

    [Fact(DisplayName = "PAY_C11 Exceptions: deleting an unknown payment plan gives 404")]
    public async Task Delete_Unknown_ReturnsNotFound()
    {
        ActionResult result = await CreateController().DeletePaymentPlanAsync(99);

        Assert.IsType<NotFoundObjectResult>(result);
    }
}
