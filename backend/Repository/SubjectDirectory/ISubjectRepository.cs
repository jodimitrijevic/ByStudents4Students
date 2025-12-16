using backend.Models;

namespace backend.Repository.SubjectDirectory
{
    public interface ISubjectRepository
    {
        Task<List<Subject>> GetAllAsync();
        Task<Subject?> GetByIdAsync(int id);
        Task<List<Subject>> GetByStudyProgramIdAsync(int studyProgramId);
    }
}
