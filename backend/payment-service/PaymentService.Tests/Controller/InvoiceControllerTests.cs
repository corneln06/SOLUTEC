using Microsoft.AspNetCore.Mvc;
using PaymentService.Api.Controller;
using PaymentService.Api.DTOs.Invoice;
using PaymentService.Api.Model;
using PaymentService.Api.Repository;
using PaymentService.Tests.Fakes;

namespace PaymentService.Tests.Controller;

public class InvoiceControllerTests
{
    private readonly InvoiceRepository repository = new(TestDb.Create());
    private readonly InvoiceController controller;

    public InvoiceControllerTests()
    {
        controller = new InvoiceController(repository);
    }

    [Fact(DisplayName = "INV_C01 Zero: with no invoices the list is empty")]
    public void GetInvoices_None_ReturnsEmptyList()
    {
        ActionResult<IEnumerable<InvoiceDto>> result = controller.GetInvoices(null);

        OkObjectResult ok = Assert.IsType<OkObjectResult>(result.Result);
        Assert.Empty(Assert.IsAssignableFrom<IEnumerable<InvoiceDto>>(ok.Value));
    }

    [Fact(DisplayName = "INV_C02 Zero: an invoice without a date gets today's date")]
    public async Task Create_NoDate_UsesToday()
    {
        ActionResult<InvoiceDto> result = await controller.CreateInvoiceAsync(new CreateInvoiceDto(1, null));

        InvoiceDto dto = Assert.IsType<InvoiceDto>(Assert.IsType<CreatedResult>(result.Result).Value);
        Assert.Equal(DateOnly.FromDateTime(DateTime.UtcNow), dto.Date);
    }

    [Fact(DisplayName = "INV_C03 One: an invoice with a date keeps that date")]
    public async Task Create_WithDate_KeepsDate()
    {
        ActionResult<InvoiceDto> result = await controller.CreateInvoiceAsync(new CreateInvoiceDto(1, new DateOnly(2026, 12, 1)));

        InvoiceDto dto = Assert.IsType<InvoiceDto>(Assert.IsType<CreatedResult>(result.Result).Value);
        Assert.Equal(new DateOnly(2026, 12, 1), dto.Date);
    }

    [Fact(DisplayName = "INV_C04 Many: filtering by installment only returns that installment's invoice")]
    public async Task GetInvoices_FilterByInstallment_ReturnsOnlyThatOne()
    {
        await repository.AddInvoiceAsync(new Invoice { InstallmentId = 1 });
        await repository.AddInvoiceAsync(new Invoice { InstallmentId = 2 });
        await repository.AddInvoiceAsync(new Invoice { InstallmentId = 3 });

        ActionResult<IEnumerable<InvoiceDto>> result = controller.GetInvoices(2);

        OkObjectResult ok = Assert.IsType<OkObjectResult>(result.Result);
        InvoiceDto only = Assert.Single(Assert.IsAssignableFrom<IEnumerable<InvoiceDto>>(ok.Value));
        Assert.Equal(2, only.InstallmentId);
    }

    [Fact(DisplayName = "INV_C05 Interface: changing the invoice date returns 204")]
    public async Task Update_Existing_ReturnsNoContent()
    {
        Invoice saved = await repository.AddInvoiceAsync(new Invoice { InstallmentId = 1, Date = new DateOnly(2026, 12, 1) });

        ActionResult result = await controller.UpdateInvoiceAsync(saved.Id, new UpdateInvoiceDto(new DateOnly(2027, 1, 1)));

        Assert.IsType<NoContentResult>(result);
    }

    [Fact(DisplayName = "INV_C06 Exceptions: an unknown invoice gives 404")]
    public async Task Get_Unknown_ReturnsNotFound()
    {
        ActionResult<InvoiceDto> result = await controller.GetInvoiceAsync(99);

        Assert.IsType<NotFoundObjectResult>(result.Result);
    }

    [Fact(DisplayName = "INV_C07 Exceptions: deleting an unknown invoice gives 404")]
    public async Task Delete_Unknown_ReturnsNotFound()
    {
        ActionResult result = await controller.DeleteInvoiceAsync(99);

        Assert.IsType<NotFoundObjectResult>(result);
    }
}
