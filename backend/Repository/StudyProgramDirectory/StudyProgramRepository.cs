using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.StudyProgramDirectory
{
    public class StudyProgramRepository : IStudyProgramRepository
    {
        private readonly AppDbContext _context;

        public StudyProgramRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<List<StudyProgram>> GetAllAsync()
        {
            return await _context.StudyPrograms
                .Include(sp => sp.Faculty)
                .Include(sp => sp.Subjects)
                .ToListAsync();
        }

        public async Task<StudyProgram?> GetByIdAsync(int id)
        {
            return await _context.StudyPrograms
                .Include(sp => sp.Faculty)
                .Include(sp => sp.Subjects)
                .FirstOrDefaultAsync(sp => sp.Id == id);
        }

        public async Task<List<StudyProgram>> GetByFacultyIdAsync(int facultyId)
        {
            return await _context.StudyPrograms
                .Where(sp => sp.FacultyId == facultyId)
                .ToListAsync();
        }

        public async Task<List<StudyProgram>> GetByFacultyAndLevelAsync(int facultyId, string studyLevel)
        {
            return await _context.StudyPrograms
                .Where(sp => sp.FacultyId == facultyId &&
                             sp.StudyLevel == studyLevel)
                .ToListAsync();
        }

        public async Task<List<string>> GetStudyLevelsByFacultyAsync(int facultyId)
        {
            return await _context.StudyPrograms
                .Where(sp => sp.FacultyId == facultyId)
                .Select(sp => sp.StudyLevel)
                .Distinct()
                .OrderBy(level => level)
                .ToListAsync();
        }

        public async Task<int> GetProgramDurationAsync(int programId)
        {
            return await _context.StudyPrograms
                .Where(sp => sp.Id == programId)
                .Select(sp => sp.Duration) 
                .FirstOrDefaultAsync();
        }

        public async Task<List<StudyProgram>> GetStudyProgramsByLevelAsync(string studyLevel)
        {
            return await _context.StudyPrograms
                .Where(sp => sp.StudyLevel == studyLevel)
                .ToListAsync();
        }
    }
}
