using Solutec.Frontend.Models.Notifications;
using Solutec.Frontend.Models.Project;

namespace Solutec.Frontend.Services.Notifications;

public interface INotificationService
{
    Task<List<NotificationDto>> GetForRoleAsync(string role);
    Task MarkAsReadAsync(long id);
    Task<List<NotificationDto>> GetForRoleAsync(string role, long? userId);
}