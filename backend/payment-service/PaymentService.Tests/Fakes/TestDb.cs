using Microsoft.EntityFrameworkCore;
using PaymentService.Api.Data;

namespace PaymentService.Tests.Fakes;

public static class TestDb
{
    public static PaymentDbContext Create()
    {
        DbContextOptions<PaymentDbContext> options = new DbContextOptionsBuilder<PaymentDbContext>()
            .UseInMemoryDatabase(Guid.NewGuid().ToString())
            .Options;
        return new PaymentDbContext(options);
    }
}
