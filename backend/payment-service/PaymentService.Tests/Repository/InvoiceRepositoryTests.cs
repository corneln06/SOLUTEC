using PaymentService.Api.Data;
using PaymentService.Api.Model;
using PaymentService.Api.Repository;
using PaymentService.Tests.Fakes;

namespace PaymentService.Tests.Repository;

public class InvoiceRepositoryTests
{
    private readonly PaymentDbContext context;
    private readonly InvoiceRepository repository;

    public InvoiceRepositoryTests()
    {
        context = TestDb.Create();
        repository = new InvoiceRepository(context);
    }

    [Fact(DisplayName = "INV_R01 Zero: an empty database has no invoices")]
    public void GetAll_EmptyDatabase_ReturnsNothing()
    {
        Assert.Empty(repository.GetAllInvoices());
    }

    [Fact(DisplayName = "INV_R02 One: a saved invoice can be found by id")]
    public async Task Add_ThenGet_ReturnsIt()
    {
        Invoice created = await repository.AddInvoiceAsync(new Invoice { InstallmentId = 1, Date = new DateOnly(2026, 12, 1) });

        Invoice found = await repository.GetInvoiceAsync(created.Id);

        Assert.Equal(1, found.InstallmentId);
    }

    [Fact(DisplayName = "INV_R03 Many: all invoices are returned")]
    public async Task GetAll_ManyInvoices_ReturnsAll()
    {
        await repository.AddInvoiceAsync(new Invoice { InstallmentId = 1 });
        await repository.AddInvoiceAsync(new Invoice { InstallmentId = 2 });
        await repository.AddInvoiceAsync(new Invoice { InstallmentId = 3 });

        Assert.Equal(3, repository.GetAllInvoices().Count());
    }

    [Fact(DisplayName = "INV_R04 Interface: changing the invoice date is saved")]
    public async Task Update_ChangeDate_SavesIt()
    {
        Invoice created = await repository.AddInvoiceAsync(new Invoice { InstallmentId = 1, Date = new DateOnly(2026, 12, 1) });
        created.Date = new DateOnly(2027, 1, 15);

        await repository.UpdateInvoiceAsync(created);

        Assert.Equal(new DateOnly(2027, 1, 15), (await repository.GetInvoiceAsync(created.Id)).Date);
    }

    [Fact(DisplayName = "INV_R05 Exceptions: getting an unknown invoice throws")]
    public async Task Get_UnknownId_Throws()
    {
        await Assert.ThrowsAsync<InvalidOperationException>(() => repository.GetInvoiceAsync(99));
    }

    [Fact(DisplayName = "INV_R06 Exceptions: updating an unknown invoice throws")]
    public async Task Update_UnknownId_Throws()
    {
        await Assert.ThrowsAsync<InvalidOperationException>(
            () => repository.UpdateInvoiceAsync(new Invoice { Id = 99, InstallmentId = 1 }));
    }
}
