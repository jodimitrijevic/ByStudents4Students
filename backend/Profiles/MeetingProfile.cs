using AutoMapper;
using backend.DTOs.MeetingDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class MeetingProfile : Profile
    {
        public MeetingProfile()
        {
            CreateMap<MeetingCreateDto,Meeting>();
        }
    }
}
