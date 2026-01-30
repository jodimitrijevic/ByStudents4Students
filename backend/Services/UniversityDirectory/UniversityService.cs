using backend.Models;
using backend.DTOs.UniversityDirectory;
using backend.Repository.UniveristyDirectory;
using backend.Services.UniversityDirectory;
using AutoMapper;

namespace backend.Services.UniversityDirectory
{
    public class UniversityService : IUniversityService
    {
        public readonly IUniversityRepository _repository;
        private readonly IMapper _mapper;

        public UniversityService(IUniversityRepository repository,IMapper mapper)
        {
            _repository = repository;
            _mapper = mapper;
        }

        public async Task<List<UniversityDto>> GetAllUniversityAsync()
        {
            var universities = await _repository.GetAllAsync();
            return _mapper.Map<List<UniversityDto>>(universities);
        }
            
        public async Task<UniversityDto?> GetUniversityByIdAsync(int id)
        {
            var university = await _repository.GetByIdAsync(id);

            if(university == null)
            {
                return null;
            }

            return _mapper.Map<UniversityDto>(university);
        }
    }
}