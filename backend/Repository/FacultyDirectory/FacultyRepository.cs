using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.FacultyDirectory
{
    public class FacultyRepository : IFacultyRepository
    {
       
        private readonly AppDbContext _context;

        public FacultyRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<List<Faculty>> GetAllAsync()
        {
            return await _context.Faculties
                                .Include(f => f.City)
                                .Include(f => f.University)
                                .ToListAsync();
        }

        public async Task<Faculty?> GetByIdAsync(int id)
        {
            return await _context.Faculties
                                .Include(f => f.City)
                                .Include(f => f.University)
                                .FirstOrDefaultAsync(f => f.Id == id);
        }

        public async Task<List<Faculty>> GetByUniversityIdAsync(int universityId)
        {
            return await _context.Faculties
                                .Where(f => f.UniversityId == universityId)
                                .Include(f => f.University)
                                .Include(f => f.City)
                                .ToListAsync();
        }

    }
}