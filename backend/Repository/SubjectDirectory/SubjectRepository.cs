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

        public async Task<Subject> CreateAsync(Subject subject)
        {
            _context.Subjects.Add(subject);
            await _context.SaveChangesAsync();
            return subject;
        }

        public async Task<bool> DeleteAsync(int id)
        {
            var entity = await _context.Subjects.FindAsync(id);
            if (entity == null) return false;

            _context.Subjects.Remove(entity);
            await _context.SaveChangesAsync();
            return true;
        }
    }
}
