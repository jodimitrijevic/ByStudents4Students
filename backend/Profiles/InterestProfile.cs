using AutoMapper;
using backend.DTOs.InterestDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class InterestProfile : Profile
    {
        public InterestProfile()
        {
            CreateMap<Interest, InterestDTO>()
                .ForMember(dest => dest.InterestCategoryName,
                opt => opt.MapFrom(src => src.InterestCategory.Name));
        }

    }
}
