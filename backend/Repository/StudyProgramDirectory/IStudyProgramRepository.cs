using backend.Models;

namespace backend.Repository.StudyProgramDirectory
{
    public interface IStudyProgramRepository
    {
        Task<List<StudyProgram>> GetAllAsync();
        Task<StudyProgram?> GetByIdAsync(int id);
    }
}
