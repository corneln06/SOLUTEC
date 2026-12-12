using Solutec.Frontend.Components;
using Solutec.Frontend.Services;
using Microsoft.AspNetCore.Components.Authorization;
using Solutec.Frontend.Auth;
using Solutec.Frontend.Services.Auth;
using Solutec.Frontend.Services.Employee;
using Solutec.Frontend.Services.Item;
using Solutec.Frontend.Services.Notifications;
using Solutec.Frontend.Services.Provider;
using Solutec.Frontend.Services.Project;
using Solutec.Frontend.Services.Step;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddRazorComponents()
    .AddInteractiveServerComponents();

// Auth service, with an HttpClient pointed at the gateway
var gatewayUrl = builder.Configuration["Gateway:BaseUrl"]!;
builder.Services.AddHttpClient<IAuthService, HttpAuthService>(c =>
    c.BaseAddress = new Uri(gatewayUrl));
builder.Services.AddHttpClient<ILocationService, HttpLocationService>(client =>
{
    client.BaseAddress = new Uri(builder.Configuration["Gateway:BaseUrl"]!);
    client.Timeout = TimeSpan.FromSeconds(10);
});
builder.Services.AddHttpClient<IProviderService, HttpProviderService>(client =>
{
    client.BaseAddress = new Uri(builder.Configuration["Gateway:BaseUrl"]!);
    client.Timeout = TimeSpan.FromSeconds(10);
});
// Employees (Users page), same base address as the auth service
builder.Services.AddHttpClient<IEmployeeService, HttpEmployeeService>(c =>
    c.BaseAddress = new Uri(gatewayUrl));
builder.Services.AddHttpClient<IItemService, HttpItemService>(c =>
    c.BaseAddress = new Uri(gatewayUrl));
builder.Services.AddHttpClient<IStepService, HttpStepService>(c =>
    c.BaseAddress = new Uri(gatewayUrl));
builder.Services.AddHttpClient<IProjectService, HttpProjectService>(c =>
    c.BaseAddress = new Uri(gatewayUrl));
builder.Services.AddScoped<SimpleAuthProvider>();
builder.Services.AddScoped<AuthenticationStateProvider>(sp => sp.GetRequiredService<SimpleAuthProvider>());
builder.Services.AddAuthorizationCore();
builder.Services.AddHttpClient<IPaymentService, HttpPaymentService>(client =>
    client.BaseAddress = new Uri(builder.Configuration["PaymentApi:BaseUrl"] ?? "http://localhost:5068/"));
builder.Services.AddHttpClient<INotificationService, HttpNotificationService>(client =>
{
    client.BaseAddress = new Uri(builder.Configuration["SchedulingApi:BaseUrl"]!);
    client.Timeout = TimeSpan.FromSeconds(10);
});
var app = builder.Build();

if (!app.Environment.IsDevelopment())
{
    app.UseExceptionHandler("/Error", createScopeForErrors: true);
    app.UseHsts();
}
app.UseStatusCodePagesWithReExecute("/not-found", createScopeForStatusCodePages: true);
app.UseHttpsRedirection();

app.UseAntiforgery();

app.MapStaticAssets();
app.MapRazorComponents<App>()
    .AddInteractiveServerRenderMode()
    .AllowAnonymous();

app.Run();