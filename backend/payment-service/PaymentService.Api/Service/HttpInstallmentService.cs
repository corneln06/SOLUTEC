using System.Text.Json;
using PaymentService.Api.DTOs.Installment;

namespace PaymentService.Api.Service;

public class HttpInstallmentService(HttpClient client) : IInstallmentService
{
    private readonly HttpClient client = client; 
    public async Task<InstallmentDto> AddInstallmentAsync(CreateInstallmentDto request)
    {
        HttpResponseMessage httpResponseMessage = await client.PostAsJsonAsync("installments", request);
        string response = await httpResponseMessage.Content.ReadAsStringAsync();
        if (!httpResponseMessage.IsSuccessStatusCode)
        {
            throw new Exception(response);
        }
        return JsonSerializer.Deserialize<InstallmentDto>(response, new JsonSerializerOptions{ PropertyNameCaseInsensitive = true})!;
    }

    public async Task<InstallmentDto> UpdateInstallmentAsync(long installmentId,
        UpdateInstallmentDto request)
    {
        HttpResponseMessage httpResponseMessage = await client.PutAsJsonAsync($"installments/{installmentId}", request);
        string response = await httpResponseMessage.Content.ReadAsStringAsync();
        if (!httpResponseMessage.IsSuccessStatusCode)
        {
            throw new Exception(response);
        }
        return JsonSerializer.Deserialize<InstallmentDto>(response, new JsonSerializerOptions{ PropertyNameCaseInsensitive = true })!;
    }

    public async Task DeleteInstallmentAsync(long installmentId)
    {
        HttpResponseMessage httpResponseMessage = await client.DeleteAsync($"installments/{installmentId}");
        string response = await httpResponseMessage.Content.ReadAsStringAsync();
        if(!httpResponseMessage.IsSuccessStatusCode){
            throw new Exception(response);}
    }

    public  async Task<InstallmentDto> GetInstallmentAsync(long installmentId)
    {
        HttpResponseMessage httpResponseMessage = await client.GetAsync($"installments/{installmentId}");
        string response = await httpResponseMessage.Content.ReadAsStringAsync();
        if(!httpResponseMessage.IsSuccessStatusCode){
            throw new Exception(response);}
        return JsonSerializer.Deserialize<InstallmentDto>(response, new JsonSerializerOptions{ PropertyNameCaseInsensitive = true })!;
    }

    public async Task<IEnumerable<InstallmentDto>> GetInstallmentsAsync(long installmentId)
    {
        HttpResponseMessage message = await client.GetAsync("installments");
        string response = await message.Content.ReadAsStringAsync();

        if (!message.IsSuccessStatusCode)
        {
            throw new Exception(response);
        }

        return JsonSerializer.Deserialize<IEnumerable<InstallmentDto>>(
            response,
            new JsonSerializerOptions { PropertyNameCaseInsensitive = true })!;
    }
}