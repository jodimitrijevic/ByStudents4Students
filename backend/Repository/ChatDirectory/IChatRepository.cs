using backend.Models;

namespace backend.Repository.ChatDirectory
{
    public interface IChatRepository
    {
        Task<List<Chat>> GetAllAsync();
        Task<Chat?> GetByIdAsync(int id);
        Task<Chat> CreateAsync(Chat chat);
        Task<bool> DeleteAsync(int id);

        Task<List<Chat>> GetMessagesByMeetingIdAsync(int meetingId, int page, int pageSize);
        Task<int> GetTotalMessageCountAsync(int meetingId);
        Task<Chat?> GetLatestMessageByMeetingIdAsync(int meetingId);
        Task<int> GetUnreadCountAsync(int meetingId, int? lastReadMessageId);
    }
}