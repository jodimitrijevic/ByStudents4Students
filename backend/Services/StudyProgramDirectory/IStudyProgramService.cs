using backend.DTOs.StudyProgramDirectory;
using backend.Models;

namespace backend.Services.StudyProgramDirectory
{
    public interface IStudyProgramService
    {
        Task<List<StudyProgramDTO>> GetAllAsync();
        Task<StudyProgramDTO?> GetByIdAsync(int id);
        Task<List<StudyProgramDTO>> GetByFacultyIdAsync(int facultyId);
        Task<List<StudyProgramDTO>> GetByFacultyAndLevelAsync(int facultyId, string studyLevel);
        Task<List<string>> GetStudyLevelsByFacultyAsync(int facultyId);
        Task<int> GetProgramDurationAsync(int programId);
        Task<List<StudyProgram>> GetProgramsByLevelAsync(string studyLevel);
    }
}
