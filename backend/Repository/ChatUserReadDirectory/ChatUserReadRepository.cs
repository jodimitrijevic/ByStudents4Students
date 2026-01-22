using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.ChatUserReadDirectory
{
    public class ChatUserReadRepository : IChatUserReadRepository
    {
        private readonly AppDbContext _context;

        public ChatUserReadRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<ChatUserRead?> GetByUserAndMeetingAsync(int userId, int meetingId)
        {
            return await _context.ChatUserReads
                .FirstOrDefaultAsync(cur => cur.UserId == userId && cur.MeetingId == meetingId);
        }

        public async Task<ChatUserRead> CreateAsync(ChatUserRead chatUserRead)
        {
            if (chatUserRead.LastReadAt == default)
            {
                chatUserRead.LastReadAt = DateTime.UtcNow;
            }

            _context.ChatUserReads.Add(chatUserRead);
            await _context.SaveChangesAsync();
            return chatUserRead;
        }

        public async Task<ChatUserRead> UpdateAsync(ChatUserRead chatUserRead)
        {
            chatUserRead.LastReadAt = DateTime.UtcNow;
            _context.ChatUserReads.Update(chatUserRead);
            await _context.SaveChangesAsync();
            return chatUserRead;
        }

        public async Task<bool> DeleteAsync(int id)
        {
            var entity = await _context.ChatUserReads.FindAsync(id);
            if (entity == null) return false;

            _context.ChatUserReads.Remove(entity);
            await _context.SaveChangesAsync();
            return true;
        }

        public async Task<bool> DeleteByUserAndMeetingAsync(int userId, int meetingId)
        {
            var entity = await GetByUserAndMeetingAsync(userId, meetingId);
            if (entity == null) return false;

            _context.ChatUserReads.Remove(entity);
            await _context.SaveChangesAsync();
            return true;
        }
    }
}
