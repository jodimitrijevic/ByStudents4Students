using backend.Models;
using backend.Repository.SubjectDirectory;

namespace backend.Services.SubjectDirectory
{
    public class SubjectService : ISubjectService
    {
        private readonly ISubjectRepository _repository;

        public SubjectService(ISubjectRepository repository)
        {
            _repository = repository;
        }

        public async Task<List<Subject>> GetAllSubjectsAsync()
            => await _repository.GetAllAsync();

        public async Task<Subject?> GetSubjectByIdAsync(int id)
            => await _repository.GetByIdAsync(id);

        public async Task<Subject> CreateSubjectAsync(Subject subject)
            => await _repository.CreateAsync(subject);

        public async Task<bool> DeleteSubjectAsync(int id)
            => await _repository.DeleteAsync(id);
    }
}
