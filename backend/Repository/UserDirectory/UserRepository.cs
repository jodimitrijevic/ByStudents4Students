using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.UserDirectory
{
    public class UserRepository : IUserRepository
    {
        private readonly AppDbContext _context;

        public UserRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<List<User>> GetAllAsync()
        {
            return await _context.Users
                .Include(u => u.Faculty)
                .Include(u => u.University)
                .Include(u => u.Interests)
                .Include(u => u.StudyProgram)
                .ToListAsync();
        }

        public async Task<User?> GetByIdAsync(int id)
        {
            return await _context.Users
                .Include(u => u.Faculty)
                .Include(u => u.University)
                .Include(u => u.Interests)
                .Include(u => u.StudyProgram)
                .FirstOrDefaultAsync(u => u.Id == id);
        }

        public async Task<User> AddAsync(User user)
        {
            _context.Users.Add(user);
            await _context.SaveChangesAsync();
            return user;
        }

        public async Task<User> UpdateAsync(User user)
        {
            _context.Users.Update(user);
            await _context.SaveChangesAsync();
            return user;
        }

        public async Task<bool> DeleteAsync(int id)
        {
            var user = await _context.Users.FindAsync(id);
            if (user == null) return false;

            _context.Users.Remove(user);
            await _context.SaveChangesAsync();
            return true;
        }
        public async Task<List<User>> GetBlockedUsersAsync(int blockerId)
        {
            var blockedUserIds = await _context.BlockedUsers
                .Where(b => b.BlockerUserId == blockerId)
                .Select(b => b.BlockedUserId)
                .ToListAsync();

            var blockedUsers = await _context.Users
                .Where(u => blockedUserIds.Contains(u.Id))
                .Include(u => u.Faculty)
                .Include(u => u.University)
                .Include(u => u.Interests)
                .Include(u => u.StudyProgram)
                .ToListAsync();

            return blockedUsers;
        }

        public async Task BlockUserAsync(int blockerId, int blockedId)
        {
            var newBlock = new BlockedUser
            {
                BlockerUserId = blockerId,
                BlockedUserId = blockedId
            };

            var existingBlock = await _context.BlockedUsers
                .FirstOrDefaultAsync(b => b.BlockerUserId == blockerId && b.BlockedUserId == blockedId);

            if (existingBlock == null)
            {
                _context.BlockedUsers.Add(newBlock);
                await _context.SaveChangesAsync();
            }
        }

        public async Task UnblockUserAsync(int blockerId, int blockedId)
        {
            var blockEntry = await _context.BlockedUsers
                .FirstOrDefaultAsync(b => b.BlockerUserId == blockerId && b.BlockedUserId == blockedId);

            if (blockEntry != null)
            {
                _context.BlockedUsers.Remove(blockEntry);
                await _context.SaveChangesAsync();
            }
        }
    }
}