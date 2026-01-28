using backend.DTOs.NotificationDirectory;

namespace backend.Services.NotificationDirectory
{
    public interface INotificationService
    {
        Task SendMeetingInvitation(MeetingInvitationDto invitationDto);
        Task UpdateUserFcmToken(FcmTokenRequest request);
        Task<bool> RemoveNotification(int notificationId);
        Task<List<AppNotificationView>> GetByUserId();
        Task SendChatNotification(string FcmToken, string title, string truncatedMessage, int receiverId, int senderId, int meetingId);
        Task<bool> RemoveRequestNotification(int meetingId, int receiverId);
    }
}
