using backend.Models;

namespace backend.Repository.ChatDirectory
{
    public interface IChatRepository
    {
        Task<List<Chat>> GetAllAsync();
        Task<Chat?> GetByIdAsync(int id);
        Task<Chat> CreateAsync(Chat chat);
        // Ne implementiramo Update jer se poruke obično ne ažuriraju, 
        // ali ostavljamo mogućnost za Delete.
        Task<bool> DeleteAsync(int id);
    }
}