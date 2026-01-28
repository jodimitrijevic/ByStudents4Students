using backend.DTOs.NotificationDirectory;
using backend.Models;

namespace backend.Repository.NotificationDirectory
{
    public interface INotificationRepository
    {
        Task UpdateUserFcmToken(int userId, string token);
        Task<string> GetUserFcmToken(int userId);
        Task SaveNotification(AppNotification notification);
        Task DeleteNotification(int notificationId);
        Task<AppNotification> GetById(int notificationId);
        Task<List<AppNotification>> GetByUserId(int userId);
        Task DeleteMeetingRequestNotification(int meetingId, int receiverId);
    }
}
