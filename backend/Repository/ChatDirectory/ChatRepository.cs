using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.ChatDirectory
{
    public class ChatRepository : IChatRepository
    {
        private readonly AppDbContext _context;

        public ChatRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<List<Chat>> GetAllAsync()
            => await _context.Chats
                .Include(c => c.User) // Uključujemo korisnika za prikaz
                .ToListAsync();

        public async Task<Chat?> GetByIdAsync(int id)
            => await _context.Chats
                .Include(c => c.User)
                .FirstOrDefaultAsync(c => c.Id == id);

        public async Task<Chat> CreateAsync(Chat chat)
        {
            // Opciono: Postavljanje Timestamp-a ako to nije automatski postavljeno u EF Core
            if (chat.Timestamp == default)
            {
                chat.Timestamp = DateTime.UtcNow;
            }

            _context.Chats.Add(chat);
            await _context.SaveChangesAsync();
            return chat;
        }

        public async Task<bool> DeleteAsync(int id)
        {
            var entity = await _context.Chats.FindAsync(id);
            if (entity == null) return false;

            _context.Chats.Remove(entity);
            await _context.SaveChangesAsync();
            return true;
        }
    }
}