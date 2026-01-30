using backend.Models;

namespace backend.Repository.ChatUserReadDirectory
{
    public interface IChatUserReadRepository
    {
        Task<ChatUserRead?> GetByUserAndMeetingAsync(int userId, int meetingId);
        Task<ChatUserRead> CreateAsync(ChatUserRead chatUserRead);
        Task<ChatUserRead> UpdateAsync(ChatUserRead chatUserRead);
        Task<bool> DeleteAsync(int id);
        Task<bool> DeleteByUserAndMeetingAsync(int userId, int meetingId);
    }
}
