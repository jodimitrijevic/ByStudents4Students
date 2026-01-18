using backend.Models;

namespace backend.Repository.StudyProgramDirectory
{
    public interface IStudyProgramRepository
    {
        Task<List<StudyProgram>> GetAllAsync();
        Task<StudyProgram?> GetByIdAsync(int id);
        Task<List<StudyProgram>> GetByFacultyIdAsync(int facultyId);
        Task<List<StudyProgram>> GetByFacultyAndLevelAsync(int facultyId, string studyLevel);
        Task<List<string>> GetStudyLevelsByFacultyAsync(int facultyId);
        Task<int> GetProgramDurationAsync(int programId);
        Task<List<StudyProgram>> GetStudyProgramsByLevelAsync(string studyLevel);
    }
}
