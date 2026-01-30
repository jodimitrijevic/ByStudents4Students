namespace backend.Services.ChatPresenceService
{
    public interface IChatPresenceService
    {
        void UserJoined(int userId, int meetingId);
        void UserLeft(int userId, int meetingId);
        bool IsUserInMeeting(int userId, int meetingId);
        void RemoveUserFromAllMeetings(int userId);
    }
}
