using backend.Models;
using backend.DTOs;
using backend.Repository.ChatDirectory;

namespace backend.Services.ChatDirectory
{
    public class ChatService : IChatService
    {
        private readonly IChatRepository _repository;

        public ChatService(IChatRepository repository)
        {
            _repository = repository;
        }

        public async Task<List<Chat>> GetAllChatsAsync()
            => await _repository.GetAllAsync();

        public async Task<Chat?> GetChatByIdAsync(int id)
            => await _repository.GetByIdAsync(id);

        public async Task<Chat> CreateChatAsync(ChatCreateDto chatDto)
        {
            // Mapiranje DTO-a u Entitet
            var chat = new Chat
            {
                MeetingId = chatDto.MeetingId,
                UserId = chatDto.UserId,
                Text = chatDto.Text,
                Timestamp = DateTime.UtcNow // Postavljanje vremena na serveru
            };

            return await _repository.CreateAsync(chat);
        }

        public async Task<bool> DeleteChatAsync(int id)
            => await _repository.DeleteAsync(id);
    }
}