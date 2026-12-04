using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace PaymentService.Api.Migrations
{
    /// <inheritdoc />
    public partial class InvoiceConfig : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropIndex(
                name: "IX_Invoices_InstallmentId",
                table: "Invoices");

            migrationBuilder.CreateIndex(
                name: "IX_Invoices_InstallmentId",
                table: "Invoices",
                column: "InstallmentId",
                unique: true);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropIndex(
                name: "IX_Invoices_InstallmentId",
                table: "Invoices");

            migrationBuilder.CreateIndex(
                name: "IX_Invoices_InstallmentId",
                table: "Invoices",
                column: "InstallmentId");
        }
    }
}
