using Microsoft.AspNetCore.Mvc;
using PaymentService.Api.DTOs.Installment;
using PaymentService.Api.Model;
using PaymentService.Api.RepositoryContracts;

namespace PaymentService.Api.Controller;

[ApiController]
[Route("/installments")]
public class InstallmentController : ControllerBase
{
    private readonly IInstallmentRepository installmentRepository;

    public InstallmentController(IInstallmentRepository installmentRepository)
    {
        this.installmentRepository = installmentRepository;
    }

    [HttpPost]
    public async Task<ActionResult<InstallmentDto>> CreateInstallmentAsync(
        [FromBody] CreateInstallmentDto request)
    {
        try
        {
            Installment installment = new()
            {
                PaymentPlanId = request.InstallmentId,
                Method = request.Method,
                Amount = request.Amount,
                DueDate = request.DueDate,
                IsPaid = false
            };

            Installment created = await installmentRepository.AddInstallmentAsync(installment);
            return Created($"/installments/{created.Id}", ToDto(created));
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    [HttpGet("{id:int}")]
    public async Task<ActionResult<InstallmentDto>> GetInstallmentAsync([FromRoute] int id)
    {
        try
        {
            Installment installment = await installmentRepository.GetInstallmentAsync(id);
            return Ok(ToDto(installment));
        }
        catch (InvalidOperationException e)
        {
            return NotFound(e.Message);
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    [HttpGet]
    public ActionResult<IEnumerable<InstallmentDto>> GetInstallments(
        [FromQuery] long? paymentPlanId)
    {
        try
        {
            IQueryable<Installment> query = installmentRepository.GetAllInstallmentsAsync();

            if (paymentPlanId is not null)
                query = query.Where(i => i.PaymentPlanId == paymentPlanId);

            List<InstallmentDto> result = query.AsEnumerable().Select(ToDto).ToList();
            return Ok(result);
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    [HttpPut("{id:int}")]
    public async Task<ActionResult> UpdateInstallmentAsync(
        [FromRoute] int id,
        [FromBody] UpdateInstallmentDto request)
    {
        try
        {
            Installment existing = await installmentRepository.GetInstallmentAsync(id);

            existing.Amount = request.Amount;
            existing.DueDate = request.DueDate;
            existing.IsPaid = request.IsPaid;

            await installmentRepository.UpdateInstallmentAsync(existing);
            return NoContent();
        }
        catch (InvalidOperationException e)
        {
            return NotFound(e.Message);
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    [HttpDelete("{id:int}")]
    public async Task<ActionResult> DeleteInstallmentAsync([FromRoute] int id)
    {
        try
        {
            await installmentRepository.DeleteInstallmentAsync(id);
            return NoContent();
        }
        catch (InvalidOperationException e)
        {
            return NotFound(e.Message);
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    private static InstallmentDto ToDto(Installment installment)
    {
        return new InstallmentDto(
            Id: installment.Id,
            PaymentId: installment.PaymentPlanId,
            Method: installment.Method,
            IsPaid: installment.IsPaid,
            Amount: installment.Amount,
            InterestAmount: installment.InterestAmount,
            DueDate: installment.DueDate,
            PaidDate: installment.PaidDate
        );
    }
}