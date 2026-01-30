using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.UserDirectory.ReportDirectory
{
    public class BlockedIdentityRepository : IBlockedIdentityRepository
    {
        private readonly AppDbContext _context;

        public BlockedIdentityRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<BlockedIdentity> CreateBlockedIdentityAsync(BlockedIdentity blockedIdentity)
        {
            blockedIdentity.BlockedAt = DateTime.UtcNow;
            _context.BlockedIdentities.Add(blockedIdentity);
            await _context.SaveChangesAsync();
            return blockedIdentity;
        }

        public async Task<bool> IsEmailBlockedAsync(string email)
        {
            return await _context.BlockedIdentities
                .AnyAsync(b => b.Email == email.ToLower());
        }

        public async Task<bool> IsEmailDomainBlockedAsync(string emailDomain)
        {
            return await _context.BlockedIdentities
                .AnyAsync(b => b.EmailDomain == emailDomain.ToLower());
        }

        public async Task<BlockedIdentity?> GetBlockedIdentityByEmailAsync(string email)
        {
            return await _context.BlockedIdentities
                .FirstOrDefaultAsync(b => b.Email == email.ToLower());
        }

        public async Task<List<BlockedIdentity>> GetAllBlockedIdentitiesAsync()
        {
            return await _context.BlockedIdentities
                .OrderByDescending(b => b.BlockedAt)
                .ToListAsync();
        }
    }
}
