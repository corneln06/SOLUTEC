using PaymentService.Api.Model;

namespace PaymentService.Tests.Model;

public class PaymentPlanTests
{
    [Fact(DisplayName = "PAY_M01 Zero: a budget of 0 gives a total of 0")]
    public void Budget_ZeroBudget_IsZero()
    {
        PaymentPlan plan = new() { BudgetWithoutTax = 0m };

        Assert.Equal(0m, plan.Budget);
    }

    [Fact(DisplayName = "PAY_M02 Zero: a new payment plan has no installments")]
    public void NewPlan_HasNoInstallments()
    {
        PaymentPlan plan = new();

        Assert.Empty(plan.Installments);
    }

    [Fact(DisplayName = "PAY_M03 One: the default tax rate is 21%")]
    public void NewPlan_DefaultTaxRate_Is21Percent()
    {
        PaymentPlan plan = new();

        Assert.Equal(0.21m, plan.TaxRate);
    }

    [Fact(DisplayName = "PAY_M04 One: 1000 without tax becomes 1210 with the default tax")]
    public void Budget_DefaultTax_AddsTwentyOnePercent()
    {
        PaymentPlan plan = new() { BudgetWithoutTax = 1000m };

        Assert.Equal(1210m, plan.Budget);
    }

    [Theory(DisplayName = "PAY_M05 Many: the total is budget x (1 + tax rate)")]
    [InlineData(100, 0.25, 125)]
    [InlineData(2000, 0.10, 2200)]
    [InlineData(50000, 0.21, 60500)]
    public void Budget_ManyCombinations_IsCorrect(decimal budget, decimal taxRate, decimal expected)
    {
        PaymentPlan plan = new() { BudgetWithoutTax = budget, TaxRate = taxRate };

        Assert.Equal(expected, plan.Budget);
    }

    [Fact(DisplayName = "PAY_M06 Boundary: a tax rate of 0 keeps the budget the same")]
    public void Budget_NoTax_StaysTheSame()
    {
        PaymentPlan plan = new() { BudgetWithoutTax = 1000m, TaxRate = 0m };

        Assert.Equal(1000m, plan.Budget);
    }

    [Fact(DisplayName = "PAY_M07 Boundary: a tax rate of 100% doubles the budget")]
    public void Budget_FullTax_Doubles()
    {
        PaymentPlan plan = new() { BudgetWithoutTax = 1000m, TaxRate = 1m };

        Assert.Equal(2000m, plan.Budget);
    }

    [Fact(DisplayName = "PAY_M08 Interface: the total updates when the budget changes")]
    public void Budget_ChangesWithBudgetWithoutTax()
    {
        PaymentPlan plan = new() { BudgetWithoutTax = 1000m };

        plan.BudgetWithoutTax = 2000m;

        Assert.Equal(2420m, plan.Budget);
    }
}
