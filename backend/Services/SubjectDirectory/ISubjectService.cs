using backend.DTOs.SubjectDirectory;
using backend.Models;

namespace backend.Services.SubjectDirectory
{
    public interface ISubjectService
    {
        Task<List<SubjectDTO>> GetAllSubjectsAsync();
        Task<SubjectDTO?> GetSubjectByIdAsync(int id);
        Task<List<SubjectDTO>> GetByStudyProgramIdAsync(int studyProgramId);
    }
}
