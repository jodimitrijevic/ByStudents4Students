using AutoMapper;
using backend.DTOs.RatingDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class RatingProfile : Profile
    {
        public RatingProfile()
        {
            CreateMap<RatingCreateDto, UserRating>()
                .ForMember(dest => dest.Id, opt => opt.Ignore())
                .ForMember(dest => dest.CreatedAt, opt => opt.Ignore())
                .ForMember(dest => dest.RatedUser, opt => opt.Ignore())
                .ForMember(dest => dest.RaterUser, opt => opt.Ignore())
                .ForMember(dest => dest.Meeting, opt => opt.Ignore());

            CreateMap<UserRating, RatingCreateDto>();
        }
    }
}
