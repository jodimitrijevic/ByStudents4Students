using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.CityDirectory
{
    public class CityRepository : ICityRepository
    {
        private readonly AppDbContext _context;

        public CityRepository(AppDbContext context)
        {
            _context = context;
        }
        
        public async Task<List<City>> GetAllAsync()
            => await _context.Cities.ToListAsync();
        public async Task<City?> GetByIdAsync(int id)
            => await _context.Cities.FindAsync(id); 
    }
}