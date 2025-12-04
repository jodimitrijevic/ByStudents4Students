using backend.DTOs;
using backend.DTOs.ChatDirectory;
using backend.Models;

namespace backend.Services.ChatDirectory
{
    public interface IChatService
    {
        Task<List<ChatReadDto>> GetAllChatsAsync();
        Task<Chat?> GetChatByIdAsync(int id);
        Task<Chat> CreateChatAsync(ChatCreateDto chatDto);
        Task<bool> DeleteChatAsync(int id);
    }
}