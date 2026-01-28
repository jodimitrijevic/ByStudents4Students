using AutoMapper;
using backend.DTOs.InterestCategoryDirectory;
using backend.DTOs.MeetingDirectory;
using backend.DTOs.UserDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class UserProfile : Profile
    {
        public UserProfile()
        {
            CreateMap<User, UserDTO>()
                .ForMember(dest => dest.FacultyName, opt => opt.MapFrom(src => src.Faculty.Name))
                .ForMember(dest => dest.UniversityName, opt => opt.MapFrom(src => src.University.Name))
                .ForMember(dest => dest.InterestIds, opt => opt.MapFrom(src => src.Interests.Select(i => i.Id)))
                .ForMember(dest => dest.InterestNames, opt => opt.MapFrom(src => src.Interests.Select(i => i.Name)));

            CreateMap<UserCreateDTO, User>();

            //CreateMap<User, UserRegisterDTO>();

            CreateMap<UserUpdateDTO, User>()
            .ForAllMembers(opts => opts.Condition((src, dest, srcMember) => srcMember != null));

            CreateMap<User, MeetingParticipantDto>()
                .ForMember(dest => dest.UserId, opt => opt.MapFrom(src => src.Id))
                .ForMember(dest => dest.University, opt => opt.MapFrom(src => src.University != null ? src.University.Name : null))
                .ForMember(dest => dest.Faculty, opt => opt.MapFrom(src => src.Faculty != null ? src.Faculty.Name : null));



            CreateMap<User, RecommendedUserDto>()
                .ForMember(d => d.UserId, opt => opt.MapFrom(s => s.Id))
                .ForMember(d => d.FirstName, opt => opt.MapFrom(s => s.FirstName))
                .ForMember(d => d.LastName, opt => opt.MapFrom(s => s.LastName))
                .ForMember(d => d.FacultyName, opt => opt.MapFrom(s => s.Faculty.Name))
                .ForMember(d => d.StudyProgramName, opt => opt.MapFrom(s => s.StudyProgram.Name))
                .ForMember(d => d.CityName, opt => opt.MapFrom(s => s.Faculty.City.Name))
                .ForMember(d => d.Status, opt => opt.MapFrom(s => s.Status))
                .ForMember(dest => dest.UserId, opt => opt.MapFrom(src => src.Id))
                .ForMember(dest => dest.CityId, opt => opt.MapFrom(src => src.Faculty.CityId))
                .ForMember(dest => dest.StudyLevel, opt => opt.MapFrom(src => src.StudyProgram.StudyLevel))
                .ForMember(dest => dest.Interests, opt => opt.MapFrom(src => src.Interests.Select(i => new UserInterestDto 
                { 
                    Id = i.Id, 
                    InterestCategoryId = i.InterestCategoryId 
                })))
                .ForMember(d => d.Latitude, opt => opt.MapFrom(s => s.Latitude))
                .ForMember(d => d.Longitude, opt => opt.MapFrom(s => s.Longitude));

            CreateMap<User, BlockedUserDTO>()
            .ForMember(dest => dest.FacultyName, opt => opt.MapFrom(src => src.Faculty != null ? src.Faculty.Name : null))
            .ForMember(dest => dest.UniversityName, opt => opt.MapFrom(src => src.University != null ? src.University.Name : null));


            
            CreateMap<User, UserWithToken>()
                .ForMember(dest => dest.FacultyName, opt => opt.MapFrom(src => src.Faculty.Name))
                .ForMember(dest => dest.UniversityName, opt => opt.MapFrom(src => src.University.Name))
                .ForMember(dest => dest.StudyProgramName, opt => opt.MapFrom(src => src.StudyProgram.Name))
                .ForMember(dest => dest.InterestIds, opt => opt.MapFrom(src => src.Interests.Select(i => i.Id)))
                .ForMember(dest => dest.InterestNames, opt => opt.MapFrom(src => src.Interests.Select(i => i.Name)))
                .ForMember(dest => dest.AccessToken, opt => opt.Ignore()) 
                .ForMember(dest => dest.RefreshToken, opt => opt.Ignore());
        }
    }
}