using AutoMapper;
using backend.DTOs.CityDirectory;
using backend.Models;

namespace backend.Profiles
{
    public class CityProfile : Profile
    {
        public CityProfile()
        {
            CreateMap<City,CityDto>();
        }
    }
}