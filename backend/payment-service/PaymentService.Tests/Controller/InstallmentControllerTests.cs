using Microsoft.AspNetCore.Mvc;
using PaymentService.Api.Controller;
using PaymentService.Api.DTOs.Installment;
using PaymentService.Api.Model;
using PaymentService.Api.Repository;
using PaymentService.Tests.Fakes;

namespace PaymentService.Tests.Controller;

public class InstallmentControllerTests
{
    private readonly InstallmentRepository repository = new(TestDb.Create());
    private readonly InstallmentController controller;

    public InstallmentControllerTests()
    {
        controller = new InstallmentController(repository);
    }

    private Task<Installment> SaveInstallment(long planId)
    {
        return repository.AddInstallmentAsync(new Installment
        {
            PaymentPlanId = planId,
            Method = "Bank transfer",
            Amount = 500m,
            DueDate = new DateOnly(2027, 1, 1)
        });
    }

    [Fact(DisplayName = "INS_C01 Zero: with no installments the list is empty")]
    public void GetInstallments_None_ReturnsEmptyList()
    {
        ActionResult<IEnumerable<InstallmentDto>> result = controller.GetInstallments(null);

        OkObjectResult ok = Assert.IsType<OkObjectResult>(result.Result);
        Assert.Empty(Assert.IsAssignableFrom<IEnumerable<InstallmentDto>>(ok.Value));
    }

    [Fact(DisplayName = "INS_C02 One: a new installment starts as unpaid")]
    public async Task Create_Valid_StartsUnpaid()
    {
        ActionResult<InstallmentDto> result = await controller.CreateInstallmentAsync(
            new CreateInstallmentDto(1, "Bank transfer", 500m, 0m, new DateOnly(2027, 1, 1)));

        InstallmentDto dto = Assert.IsType<InstallmentDto>(Assert.IsType<CreatedResult>(result.Result).Value);
        Assert.False(dto.IsPaid);
        Assert.Null(dto.PaidDate);
    }

    [Fact(DisplayName = "INS_C03 Many: filtering by payment plan only returns that plan's installments")]
    public async Task GetInstallments_FilterByPlan_ReturnsOnlyThatPlan()
    {
        await SaveInstallment(1);
        await SaveInstallment(1);
        await SaveInstallment(2);

        ActionResult<IEnumerable<InstallmentDto>> result = controller.GetInstallments(1);

        OkObjectResult ok = Assert.IsType<OkObjectResult>(result.Result);
        Assert.Equal(2, Assert.IsAssignableFrom<IEnumerable<InstallmentDto>>(ok.Value).Count());
    }

    [Fact(DisplayName = "INS_C04 Boundary: marking as paid without a payment date gives 400")]
    public async Task Update_PaidWithoutDate_ReturnsBadRequest()
    {
        Installment saved = await SaveInstallment(1);

        ActionResult result = await controller.UpdateInstallmentAsync(saved.Id,
            new UpdateInstallmentDto("Bank transfer", 500m, 0m, new DateOnly(2027, 1, 1), true, null));

        Assert.IsType<BadRequestObjectResult>(result);
    }

    [Fact(DisplayName = "INS_C05 Boundary: marking as unpaid removes the payment date")]
    public async Task Update_Unpaid_ClearsPaidDate()
    {
        Installment saved = await SaveInstallment(1);

        await controller.UpdateInstallmentAsync(saved.Id,
            new UpdateInstallmentDto("Bank transfer", 500m, 0m, new DateOnly(2027, 1, 1), false, new DateOnly(2026, 12, 1)));

        Assert.Null((await repository.GetInstallmentAsync(saved.Id)).PaidDate);
    }

    [Fact(DisplayName = "INS_C06 Interface: marking as paid with a date returns 204 and saves it")]
    public async Task Update_PaidWithDate_ReturnsNoContent()
    {
        Installment saved = await SaveInstallment(1);

        ActionResult result = await controller.UpdateInstallmentAsync(saved.Id,
            new UpdateInstallmentDto("Bank transfer", 500m, 0m, new DateOnly(2027, 1, 1), true, new DateOnly(2026, 12, 1)));

        Assert.IsType<NoContentResult>(result);
        Installment updated = await repository.GetInstallmentAsync(saved.Id);
        Assert.True(updated.IsPaid);
        Assert.Equal(new DateOnly(2026, 12, 1), updated.PaidDate);
    }

    [Fact(DisplayName = "INS_C07 Exceptions: an unknown installment gives 404")]
    public async Task Get_Unknown_ReturnsNotFound()
    {
        ActionResult<InstallmentDto> result = await controller.GetInstallmentAsync(99);

        Assert.IsType<NotFoundObjectResult>(result.Result);
    }

    [Fact(DisplayName = "INS_C08 Exceptions: updating an unknown installment gives 404")]
    public async Task Update_Unknown_ReturnsNotFound()
    {
        ActionResult result = await controller.UpdateInstallmentAsync(99,
            new UpdateInstallmentDto("Bank transfer", 500m, 0m, new DateOnly(2027, 1, 1), false, null));

        Assert.IsType<NotFoundObjectResult>(result);
    }
}
