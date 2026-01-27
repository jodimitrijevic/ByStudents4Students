using backend.Models;

namespace backend.Repository.UserDirectory.ReportDirectory
{
    public interface IBlockedIdentityRepository
    {
        Task<BlockedIdentity> CreateBlockedIdentityAsync(BlockedIdentity blockedIdentity);
        Task<bool> IsEmailBlockedAsync(string email);
        Task<bool> IsEmailDomainBlockedAsync(string emailDomain);
        Task<BlockedIdentity?> GetBlockedIdentityByEmailAsync(string email);
        Task<List<BlockedIdentity>> GetAllBlockedIdentitiesAsync();
    }
}
