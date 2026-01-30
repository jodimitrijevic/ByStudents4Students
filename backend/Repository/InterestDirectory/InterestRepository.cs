using backend.Models;
using Microsoft.EntityFrameworkCore;

public class InterestRepository : IInterestRepository
{
    private readonly AppDbContext _context;

    public InterestRepository(AppDbContext context)
    {
        _context = context;
    }

    public async Task<List<Interest>> GetAllAsync()
    {
        return await _context.Interests
                             .Include(i => i.InterestCategory)
                             .ToListAsync();
    }

    public async Task<Interest?> GetByIdAsync(int id)
    {
        return await _context.Interests
                             .Include(i => i.InterestCategory)
                             .FirstOrDefaultAsync(i => i.Id == id);
    }
    public async Task<List<Interest>> GetByCategoryAsync(int categoryId)
    {
        return await _context.Interests
            .Include(i => i.InterestCategory)
            .Where(i => i.InterestCategoryId == categoryId)
            .ToListAsync();
    }
}