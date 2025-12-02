using backend.Models;
using backend.DTOs;

namespace backend.Services.ChatDirectory
{
    public interface IChatService
    {
        Task<List<Chat>> GetAllChatsAsync();
        Task<Chat?> GetChatByIdAsync(int id);
        Task<Chat> CreateChatAsync(ChatCreateDto chatDto);
        Task<bool> DeleteChatAsync(int id);
    }
}