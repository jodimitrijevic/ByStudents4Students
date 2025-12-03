using AutoMapper;
using backend.DTOs.InterestCategoryDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class InterestCategoryProfile : Profile
    {
        public InterestCategoryProfile()
        {
            CreateMap<InterestCategory, InterestCategoryDTO>();
        }

    }
}
