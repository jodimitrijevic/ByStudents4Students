using AutoMapper;
using backend.DTOs;
using backend.DTOs.MeetingDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class MeetingProfile : Profile
    {
        public MeetingProfile()
        {
            CreateMap<MeetingCreateUpdateDto,Meeting>();
            CreateMap<Meeting, MeetingDetailsDto>()
                .ForMember(dest => dest.UserId, opt => opt.MapFrom(src => src.UserId))
                .ForMember(dest => dest.UserFullName, opt => opt.MapFrom(src =>
                    src.User != null ? src.User.FirstName + " " + src.User.LastName : "Unknown"));
        }
    }
}
