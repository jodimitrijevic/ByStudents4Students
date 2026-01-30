using backend.DTOs.MeetingDirectory;
using backend.Models;

namespace backend.Repository.MeetingDirectory
{
    public interface IMeetingRepository
    {
        Task<User?> GetUserByIdAsync(int userId);
        Task<List<Meeting>> GetAllAsync();
        Task<Meeting?> GetByIdAsync(int id);
        Task<Meeting?> GetByIdForUpdateAsync(int id);
        Task<Meeting> CreateAsync(Meeting meeting);
        Task<Meeting?> UpdateAsync(Meeting meeting);
        Task<bool> DeleteAsync(int id);
        Task<List<Meeting>> GetMeetingHistoryForUserAsync(int userId);
        Task<List<Meeting>> GetActiveMeetingsForUserAsync(int userId);
        Task<List<User>> GetParticipantsAsync(int meetingId);
        Task<bool> RemoveParticipantAsync(int meetingId, int userId);
        Task<List<User>> GetRequestsAsync(int meetingId);
        Task<bool> RemoveRequestAsync(int meetingId, int userId);
        Task<List<User>> GetOtherParticipantsAsync(int meetingId, int userId);
        Task<bool> IsUserMeetingMemberAsync(int userId, int meetingId);
        Task<List<Meeting>> GetMeetingsForUserAsync(int userId);
        Task<List<int>> GetMeetingIdsForUserAsync(int userId);
        Task<Meeting?> GetMeetingWithParticipantsAsync(int meetingId);
        Task<List<Meeting>> GetOpenMeetingsExcludingUserAsync(int userId);
        Task AddUserToPublicMeetingNavigationAsync(int meetingId, int userId);
        IQueryable<Meeting> GetOpenMeetingsExcludingUserQuery(int userId);
        Task<bool> InviteUsersToMeetingAsync(int meetingId, List<int> userIds);
        Task AddUserToPrivateMeetingNavigationAsync(int meetingId, int userId);
        Task<Meeting?> GetByIdAsyncInv(int id);
    }
}