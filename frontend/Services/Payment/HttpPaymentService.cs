using System.Net.Http.Json;
using Solutec.Frontend.Models;
using Solutec.Frontend.Models.Installments;
using Solutec.Frontend.Models.PaymentPlan;

namespace Solutec.Frontend.Services;

public class HttpPaymentService : IPaymentService
{
    private readonly HttpClient http;

    public HttpPaymentService(HttpClient http)
    {
        this.http = http;
    }

    public async Task<List<PaymentPlanOverviewDto>> GetOverviewAsync()
    {
        var response = await SendAsync(() => http.GetAsync("payment-plans/overview"));
        return await response.Content.ReadFromJsonAsync<List<PaymentPlanOverviewDto>>() ?? new();
    }

    public async Task<List<InstallmentDto>> GetInstallmentsAsync(long paymentPlanId)
    {
        var response = await SendAsync(() => http.GetAsync($"installments?paymentPlanId={paymentPlanId}"));
        return await response.Content.ReadFromJsonAsync<List<InstallmentDto>>() ?? new();
    }

    public async Task<InstallmentDto> AddInstallmentAsync(CreateInstallmentRequest request)
    {
        var response = await SendAsync(() => http.PostAsJsonAsync("installments", request));
        return (await response.Content.ReadFromJsonAsync<InstallmentDto>())!;
    }

    public async Task UpdateInstallmentAsync(long installmentId, UpdateInstallmentRequest request)
    {
        await SendAsync(() => http.PutAsJsonAsync($"installments/{installmentId}", request));
    }

    private static async Task<HttpResponseMessage> SendAsync(Func<Task<HttpResponseMessage>> send)
    {
        HttpResponseMessage response;
        try
        {
            response = await send();
        }
        catch (HttpRequestException)
        {
            throw new ApiException("Could not reach the payment service.");
        }

        if (!response.IsSuccessStatusCode)
        {
            string body = await response.Content.ReadAsStringAsync();
            throw new ApiException(string.IsNullOrWhiteSpace(body)
                ? $"Request failed ({(int)response.StatusCode})."
                : body);
        }

        return response;
    }

    public async Task CreatePaymentPlanAsync(CreatePaymentPlanRequest request)
    {
        await SendAsync(() => http.PostAsJsonAsync("payment-plans", request));
    }

    public async Task DeleteInstallmentAsync(long installmentId)
    {
        await SendAsync(() => http.DeleteAsync($"installments/{installmentId}"));
    }

    public async Task UpdatePaymentPlanAsync(long paymentPlanId, UpdatePaymentPlanRequest request)
    {
        await SendAsync(() => http.PutAsJsonAsync($"payment-plans/{paymentPlanId}", request));
    }

    public async Task<decimal> GetProjectBudgetAsync(long projectId)
    {
        var response = await SendAsync(() => http.GetAsync($"payment-plans/project/{projectId}/budget"));
        return await response.Content.ReadFromJsonAsync<decimal>();
    }
}