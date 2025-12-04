using AutoMapper;
using backend.DTOs;
using backend.DTOs.ChatDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class ChatProfile : Profile
    {
        public ChatProfile()
        {
            CreateMap<ChatCreateDto, Chat>();
            CreateMap<Chat, ChatReadDto>();
        }
    }
}
