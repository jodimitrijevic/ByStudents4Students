using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.InterestCategoryDirectory
{
    public class InterestCategoryRepository : IInterestCategoryRepository
    {
        private readonly AppDbContext _context;

        public InterestCategoryRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<List<InterestCategory>> GetAllAsync()
        {
            return await _context.InterestCategories
                         .Include(c => c.Interests)
                         .ToListAsync();
        }

        public async Task<InterestCategory?> GetByIdAsync(int id)
        {
            return await _context.InterestCategories.FirstOrDefaultAsync(c => c.Id == id);
        }
    }
}