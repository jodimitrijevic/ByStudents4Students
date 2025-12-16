using AutoMapper;
using backend.DTOs.FacultyDirectory;
using backend.Models;
using backend.Repository.FacultyDirectory;
using Microsoft.EntityFrameworkCore;

namespace backend.Services.FacultyDirectory
{
   
    public class FacultyService : IFacultyService
    {
        private readonly IFacultyRepository _repository;
        private readonly IMapper _mapper;

        public FacultyService(IFacultyRepository repository,IMapper mapper)
        {
            _repository = repository;
            _mapper = mapper;
        }

        public async Task<List<FacultyDTO>> GetAllFacultyAsync()
        {
            var faculties = await _repository.GetAllAsync();

            return _mapper.Map<List<FacultyDTO>>(faculties);
        }

        public async Task<FacultyDTO?> GetFacultyByIdAsync(int id)
        {
            var faculty = await _repository.GetByIdAsync(id);

            if (faculty == null)
            {
                return null;
            }

            return _mapper.Map<FacultyDTO>(faculty);
        }

        public async Task<List<FacultyDTO>> GetFacultiesByUniversityIdAsync(int universityId)
        {
            var faculties = await _repository.GetByUniversityIdAsync(universityId);

            return _mapper.Map<List<FacultyDTO>>(faculties);
        }
    }
}