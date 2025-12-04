using backend.Models;
using backend.Repository.CityDirectory;
using AutoMapper;
using backend.DTOs.CityDirectory;

namespace backend.Services.CityDirectory
{
    public class CityService : ICityService
    {
        private readonly ICityRepository _repository;
        private readonly IMapper _mapper;

        public CityService(ICityRepository repository,IMapper mapper)
        {
            _repository = repository;
            _mapper = mapper;
        }

        public async Task<List<CityDto>> GetAllCityAsync()
        {
            var cities = await _repository.GetAllAsync();
            return _mapper.Map<List<CityDto>>(cities);
        }
        
        public async Task<CityDto?> GetCityByIdAsync(int id)
        {
            var city = await _repository.GetByIdAsync(id);

            if(city == null)
            {
                return null;
            }

            return _mapper.Map<CityDto>(city);
        }
    }
}