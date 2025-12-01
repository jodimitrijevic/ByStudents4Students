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
          =>  await _context.Faculties.ToListAsync();
        

        public async Task<Faculty?> GetByIdAsync(int id)
           => await _context.Faculties.FindAsync(id);
        
    }
}