using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.UniveristyDirectory
{
    public class UniversityRepository : IUniversityRepository
    {
        private readonly AppDbContext _context;

        public UniversityRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<List<University>> GetAllAsync()
            => await _context.Universities.ToListAsync();

        public async Task<University?> GetByIdAsync(int id)
            => await _context.Universities.FindAsync(id);
    }
}