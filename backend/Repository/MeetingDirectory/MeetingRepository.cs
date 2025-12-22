using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.MeetingDirectory
{
    public class MeetingRepository : IMeetingRepository
    {
        private readonly AppDbContext _context;

        public MeetingRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<User?> GetUserByIdAsync(int userId)
        {
            return await _context.Users.FindAsync(userId);
        }

        public async Task<List<Meeting>> GetAllAsync()
        {
            return await _context.Meetings
                .Include(m => m.Subject)
                .Include(m => m.User)
                .Include(m => m.Participants)
                    .ThenInclude(p => p.User)
                .ToListAsync();
        }

        public async Task<Meeting?> GetByIdAsync(int id)
        {
            return await _context.Meetings
                .Include(m => m.Subject)
                .Include(m => m.User)
                .Include(m => m.Participants)
                    .ThenInclude(p => p.User)
                .FirstOrDefaultAsync(m => m.Id == id);
        }

        public async Task<Meeting> CreateAsync(Meeting meeting)
        {
            _context.Meetings.Add(meeting);
            await _context.SaveChangesAsync();
            return meeting;
        }

        public async Task<Meeting?> UpdateAsync(Meeting meeting)
        {
            var existingMeeting = await _context.Meetings.FindAsync(meeting.Id);
            if (existingMeeting == null) return null;

            _context.Entry(existingMeeting).CurrentValues.SetValues(meeting);
            await _context.SaveChangesAsync();
            return existingMeeting;
        }

        public async Task<bool> DeleteAsync(int id)
        {
            var entity = await _context.Meetings.FindAsync(id);
            if (entity == null) return false;

            _context.Meetings.Remove(entity);
            await _context.SaveChangesAsync();
            return true;
        }

        public async Task<List<Meeting>> GetMeetingHistoryForUserAsync(int userId)
        {
            var now = DateTime.Now;

            return await _context.Meetings
                .Include(m => m.Subject)
                .Include(m => m.User)
                .Include(m => m.Participants)
                .Where(m => m.Participants.Any(p => p.UserId == userId))
                .Where(m => m.EndTime < now)
                .OrderByDescending(m => m.StartTime)
                .ToListAsync();
        }

        public async Task<List<Meeting>> GetActiveMeetingsForUserAsync(int userId)
        {
            var now = DateTime.Now;

            return await _context.Meetings
                .Include(m => m.Subject)
                .Include(m => m.User)
                .Include(m => m.Participants)
                .Where(m => m.Participants.Any(p => p.UserId == userId))
                .Where(m => m.StartTime > now)
                .OrderBy(m => m.StartTime)
                .ToListAsync();
        }
    }
}
