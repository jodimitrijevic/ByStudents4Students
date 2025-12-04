using AutoMapper;
using backend.DTOs;
using backend.Models;

namespace backend.Profiles
{
    public class MeetingProfile : Profile
    {
        public MeetingProfile()
        {
            CreateMap<MeetingCreateUpdateDto,Meeting>();
        }
    }
}
