using backend.DTOs;
using backend.DTOs.ChatDirectory;
using backend.Models;
using static backend.DTOs.ChatDirectory.ChatDtos;

namespace backend.Services.ChatDirectory
{
    public interface IChatService
    {
        Task<List<ChatReadDto>> GetAllChatsAsync();
        Task<Chat?> GetChatByIdAsync(int id);
        Task<Chat> CreateChatAsync(ChatCreateDto chatDto);
        Task<bool> DeleteChatAsync(int id);
        Task<ChatMessageDto> SaveMessageAsync(int userId, int meetingId, string text);
        Task<PaginatedMessagesDto> GetMeetingMessagesAsync(int meetingId, int userId, int page = 1, int pageSize = 50);
        Task<List<ChatListItemDto>> GetUserChatsAsync(int userId);
        Task<ChatDetailsDto> GetChatDetailsAsync(int meetingId, int userId);
        Task<bool> IsUserMeetingMemberAsync(int userId, int meetingId);
        Task<List<int>> GetUserMeetingsAsync(int userId);
        Task RemoveUserFromMeetingAsync(int userId, int meetingId);
        Task<int> GetUnreadMessageCountAsync(int userId, int meetingId);
        Task MarkMessagesAsReadAsync(int userId, int meetingId, int lastReadMessageId);
        Task<int?> GetLastReadMessageIdAsync(int userId, int meetingId);
        //Task SendChatNotificationsAsync(int meetingId, int senderId, string messageText);
        Task<bool> CanUserWriteToMeetingAsync(int userId, int meetingId);
        Task<List<User>> GetOtherParticipantsAsync(int meetingId, int userId);

    }
}