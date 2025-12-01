using backend.Models;
using backend.Repository.FacultyDirectory;

namespace backend.Services.FacultyDirectory
{
   
    public class FacultyService : IFacultyService
    {
        private readonly IFacultyRepository _repository;

        public FacultyService(IFacultyRepository repository)
        {
            _repository = repository;
        }

        public async Task<List<Faculty>> GetAllFacultyAsync()
            => await _repository.GetAllAsync();

        public async Task<Faculty?> GetFacultyByIdAsync(int id)
            => await _repository.GetByIdAsync(id);
    }
}