using Microsoft.EntityFrameworkCore;
using PaymentService.Api.Data;
using PaymentService.Api.Grpc;
using PaymentService.Api.Repository;
using PaymentService.Api.RepositoryContracts;
using PaymentService.Api.Service;
using PaymentService.Api.Service.Grpc;

DotNetEnv.Env.Load();
var builder = WebApplication.CreateBuilder(args);

var connStr = builder.Configuration.GetConnectionString("PaymentDB");
var coreAddress = builder.Configuration["CoreGrpc:Address"];
var useFakeCore = builder.Configuration.GetValue<bool>("CoreGrpc:UseFake");
Console.WriteLine($"Conn string loaded: {(connStr is null ? "NO" : "YES")}");
Console.WriteLine($"Core gRPC: {(useFakeCore ? "FAKE" : coreAddress)}");

builder.Services.AddControllers();
builder.Services.AddOpenApi();

builder.Services.AddDbContext<PaymentDbContext>(options =>
    options.UseNpgsql(connStr));

builder.Services.AddScoped<IInstallmentRepository, InstallmentRepository>();
builder.Services.AddScoped<IPaymentPlanRepository, PaymentPlanRepository>();
builder.Services.AddScoped<IInvoiceRepository, InvoiceRepository>();

if (useFakeCore)
{
    builder.Services.AddScoped<ICoreProjectClient, FakeCoreProjectClient>();
}
else
{
    builder.Services.AddGrpcClient<ProjectService.ProjectServiceClient>(options =>
    {
        var coreAddress = builder.Configuration["CoreGrpc:Address"];
        options.Address = new Uri(coreAddress ?? "http://localhost:9090");
    });
    builder.Services.AddScoped<ICoreProjectClient, GrpcCoreProjectClient>();
}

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