using AutoMapper;
using backend.DTOs.UniversityDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class UniversityProfile : Profile
    {
        public UniversityProfile()
        {
            CreateMap<University,UniversityDto>();
        }
    }
}