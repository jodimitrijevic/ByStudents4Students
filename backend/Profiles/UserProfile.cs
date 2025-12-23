using AutoMapper;
using backend.DTOs.InterestCategoryDirectory;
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
        }

    }
}