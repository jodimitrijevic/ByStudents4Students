using AutoMapper;
using backend.DTOs.FacultyDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class FacultyProfile : Profile
    {
        public FacultyProfile()
        {
            CreateMap<Faculty,FacultyDTO>()
            .ForMember(
                    dest => dest.CityName,
                    opt => opt.MapFrom(src => src.City.Name)
            )
            .ForMember(
                    dest => dest.UniversityName,
                    opt => opt.MapFrom(src => src.University.Name)
            );
        }
    }
}