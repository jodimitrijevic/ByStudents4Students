using backend.Models;

namespace backend.Services.SubjectDirectory
{
    public interface ISubjectService
    {
        Task<List<Subject>> GetAllSubjectsAsync();
        Task<Subject?> GetSubjectByIdAsync(int id);
        Task<Subject> CreateSubjectAsync(Subject subject);
        Task<bool> DeleteSubjectAsync(int id);
    }
}
