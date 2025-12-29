using backend.DTOs.NotificationDirectory;

namespace backend.Services.NotificationDirectory
{
    public interface INotificationService
    {
        Task SendMeetingInvitation(MeetingInvitationDto invitationDto);
        Task UpdateUserFcmToken(FcmTokenRequest request);
        Task<bool> RemoveNotification(int notificationId);
        Task<List<AppNotificationView>> GetByUserId();
    }
}
