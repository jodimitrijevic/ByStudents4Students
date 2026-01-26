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
            CreateMap<MeetingCreateDto,Meeting>();

            CreateMap<Meeting, MeetingDetailsDto>()
                .ForMember(dest => dest.Subject,
                    opt => opt.MapFrom(src => src.Subject != null ? src.Subject.Name : null))
                .ForMember(dest => dest.UserId, opt => opt.MapFrom(src => src.UserId))
                .ForMember(dest => dest.UserFullName, opt => opt.MapFrom(src =>
                    src.User != null ? src.User.FirstName + " " + src.User.LastName : "Unknown"))
                .ForMember(dest => dest.ActivityTypeId, opt => opt.MapFrom(src => src.ActivityTypeId))
                .ForMember(dest => dest.ActivityTypeName, opt => opt.Ignore())
                .ForMember(dest => dest.GroupType, opt => opt.MapFrom(src => src.GroupType));  // ✅ Dodaj
            CreateMap<Meeting, MeetingViewUpdateDto>()
                .ForMember(dest => dest.IsOnline, opt => opt.MapFrom(src => string.IsNullOrEmpty(src.Location)));

            CreateMap<Meeting, MeetingViewDTO>();
            CreateMap<Meeting, RecommendedMeetingDto>();
            CreateMap<Meeting, MeetingHistoryDetailsDto>()
                .ForMember(dest => dest.Subject,
                    opt => opt.MapFrom(src => src.Subject != null ? src.Subject.Name : null))
                .ForMember(dest => dest.ActivityTypeId, opt => opt.MapFrom(src => src.ActivityTypeId))
                .ForMember(dest => dest.ActivityTypeName, opt => opt.Ignore());
        }
    }
}
