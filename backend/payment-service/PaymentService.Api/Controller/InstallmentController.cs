using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Npgsql;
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
                PaymentPlanId = request.PaymentPlanId,
                Method = request.Method,
                Amount = request.Amount,
                InterestAmount = request.InterestAmount,
                DueDate = request.DueDate,
                IsPaid = false,
                PaidDate = null
            };

            Installment created = await installmentRepository.AddInstallmentAsync(installment);
            return Created($"/installments/{created.Id}", ToDto(created));
        }
        catch (DbUpdateException e) when (e.InnerException is PostgresException { SqlState: "23503" })
        {
            return BadRequest($"Payment plan {request.PaymentPlanId} does not exist.");
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    [HttpGet("{id:long}")]
    public async Task<ActionResult<InstallmentDto>> GetInstallmentAsync([FromRoute] long id)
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
            IQueryable<Installment> query = installmentRepository.GetAllInstallments();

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

    [HttpPut("{id:long}")]
    public async Task<ActionResult> UpdateInstallmentAsync(
        [FromRoute] long id,
        [FromBody] UpdateInstallmentDto request)
    {
        if (request.IsPaid && request.PaidDate is null)
            return BadRequest("Payment date is required for paid installments.");

        try
        {
            Installment existing = await installmentRepository.GetInstallmentAsync(id);

            existing.Method = request.Method;
            existing.Amount = request.Amount;
            existing.InterestAmount = request.InterestAmount;
            existing.DueDate = request.DueDate;
            existing.IsPaid = request.IsPaid;
            existing.PaidDate = request.IsPaid ? request.PaidDate : null;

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

    [HttpDelete("{id:long}")]
    public async Task<ActionResult> DeleteInstallmentAsync([FromRoute] long id)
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
            PaymentPlanId: installment.PaymentPlanId,
            Method: installment.Method,
            IsPaid: installment.IsPaid,
            Amount: installment.Amount,
            InterestAmount: installment.InterestAmount,
            DueDate: installment.DueDate,
            PaidDate: installment.PaidDate
        );
    }
}