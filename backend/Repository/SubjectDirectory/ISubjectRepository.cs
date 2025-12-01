using backend.Models;

namespace backend.Repository.SubjectDirectory
{
    public interface ISubjectRepository
    {
        Task<List<Subject>> GetAllAsync();
        Task<Subject?> GetByIdAsync(int id);
        Task<Subject> CreateAsync(Subject subject);
        Task<bool> DeleteAsync(int id);
    }
}
