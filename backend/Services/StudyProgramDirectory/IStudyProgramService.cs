using backend.DTOs.StudyProgramDirectory;
using backend.Models;

namespace backend.Services.StudyProgramDirectory
{
    public interface IStudyProgramService
    {
        Task<List<StudyProgramDTO>> GetAllAsync();
        Task<StudyProgramDTO?> GetByIdAsync(int id);
        Task<List<StudyProgramDTO>> GetByFacultyIdAsync(int facultyId);
    }
}
