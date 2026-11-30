using Microsoft.EntityFrameworkCore;
using PaymentService.Api.Data;
using PaymentService.Api.Repository;
using PaymentService.Api.RepositoryContracts;

DotNetEnv.Env.Load();
var builder = WebApplication.CreateBuilder(args);

var connStr = builder.Configuration.GetConnectionString("PaymentDB");
var coreAddress = builder.Configuration["CoreGrpc:Address"];
Console.WriteLine($"Conn string loaded: {(connStr is null ? "NO" : "YES")}");

builder.Services.AddControllers();
builder.Services.AddOpenApi();

builder.Services.AddDbContext<PaymentDbContext>(options =>
    options.UseNpgsql(connStr));

builder.Services.AddScoped<IInstallmentRepository, InstallmentRepository>();
builder.Services.AddScoped<IPaymentPlanRepository, PaymentPlanRepository>();
builder.Services.AddScoped<IInvoiceRepository, InvoiceRepository>();

var app = builder.Build();

if (app.Environment.IsDevelopment())
{
    app.MapOpenApi();
    app.UseSwaggerUI(options =>
    {
        options.SwaggerEndpoint("/openapi/v1.json", "PaymentService API");
    });
}

app.UseHttpsRedirection();
app.UseAuthorization();
app.MapControllers();

app.Run();