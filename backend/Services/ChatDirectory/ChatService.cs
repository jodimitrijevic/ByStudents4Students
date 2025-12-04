using AutoMapper;
using backend.DTOs;
using backend.DTOs.ChatDirectory;
using backend.Models;
using backend.Repository.ChatDirectory;

namespace backend.Services.ChatDirectory
{
    public class ChatService : IChatService
    {
        private readonly IChatRepository _repository;
        private readonly IMapper _mapper;

        public ChatService(IChatRepository repository,IMapper mapper)
        {
            _repository = repository;
            _mapper = mapper;
        }

        public async Task<List<ChatReadDto>> GetAllChatsAsync()
        {
            var chats = await _repository.GetAllAsync();
            
            return _mapper.Map<List<ChatReadDto>>(chats);
        }

        public async Task<Chat?> GetChatByIdAsync(int id)
            => await _repository.GetByIdAsync(id);

        public async Task<Chat> CreateChatAsync(ChatCreateDto chatDto)
        {
            var chat = _mapper.Map<Chat>(chatDto);

            return await _repository.CreateAsync(chat);
        }

        public async Task<bool> DeleteChatAsync(int id)
            => await _repository.DeleteAsync(id);

    }
}