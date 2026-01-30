using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.SubjectDirectory
{
    public class SubjectRepository : ISubjectRepository
    {
        private readonly AppDbContext _context;

        public SubjectRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<List<Subject>> GetAllAsync()
            => await _context.Subjects.ToListAsync();

        public async Task<Subject?> GetByIdAsync(int id)
            => await _context.Subjects.FindAsync(id);

        public async Task<List<Subject>> GetByStudyProgramIdAsync(int studyProgramId)
        {
            return await _context.Subjects
                .Where(s => s.StudyProgramId == studyProgramId)
                .Include(s => s.StudyProgram)
                .ToListAsync();
        }

        public async Task<List<int>> GetYearsByProgramAsync(int programId)
        {
            return await _context.Subjects
                .Where(s => s.StudyProgramId == programId)
                .Select(s => s.StudyYear)
                .Distinct()
                .OrderBy(y => y)
                .ToListAsync();
        }

        public async Task<List<Subject>> GetSubjectsByProgramAndYearAsync(int programId, int year)
        {
            return await _context.Subjects
                .Where(s => s.StudyProgramId == programId && s.StudyYear == year)
                .ToListAsync();
        }
    }
}
