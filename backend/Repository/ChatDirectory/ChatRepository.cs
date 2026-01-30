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
                .Include(c => c.User)
                .Where(c => !c.IsDeleted)
                .ToListAsync();

        public async Task<Chat?> GetByIdAsync(int id)
            => await _context.Chats
                .Include(c => c.User)
                .FirstOrDefaultAsync(c => c.Id == id && !c.IsDeleted);

        public async Task<Chat> CreateAsync(Chat chat)
        {
            if (chat.Timestamp == default)
            {
                chat.Timestamp = DateTime.UtcNow;
            }
            
            chat.IsDeleted = false;

            _context.Chats.Add(chat);
            await _context.SaveChangesAsync();
 
            await _context.Entry(chat)
                .Reference(c => c.User)
                .LoadAsync();

            return chat;
        }

        public async Task<bool> DeleteAsync(int id)
        {
            var entity = await _context.Chats.FindAsync(id);
            if (entity == null) return false;

            entity.IsDeleted = true;
            _context.Chats.Update(entity);
            await _context.SaveChangesAsync();
            return true;
        }


        public async Task<List<Chat>> GetMessagesByMeetingIdAsync(int meetingId, int page, int pageSize)
        {
            var skip = (page - 1) * pageSize;

            return await _context.Chats
                .Where(c => c.MeetingId == meetingId && !c.IsDeleted)
                .OrderByDescending(c => c.Timestamp)
                .Skip(skip)
                .Take(pageSize)
                .Include(c => c.User)
                .ToListAsync();
        }

        public async Task<int> GetTotalMessageCountAsync(int meetingId)
        {
            return await _context.Chats
                .Where(c => c.MeetingId == meetingId && !c.IsDeleted)
                .CountAsync();
        }

        public async Task<Chat?> GetLatestMessageByMeetingIdAsync(int meetingId)
        {
            return await _context.Chats
                .Where(c => c.MeetingId == meetingId && !c.IsDeleted)
                .OrderByDescending(c => c.Timestamp)
                .FirstOrDefaultAsync();
        }

        public async Task<int> GetUnreadCountAsync(int meetingId, int? lastReadMessageId)
        {
            if (lastReadMessageId == null)
            {
                return await _context.Chats
                    .Where(c => c.MeetingId == meetingId && !c.IsDeleted)
                    .CountAsync();
            }

            return await _context.Chats
                .Where(c => c.MeetingId == meetingId && 
                           !c.IsDeleted && 
                           c.Id > lastReadMessageId)
                .CountAsync();
        }
    }
}