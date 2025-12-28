using backend.DTOs.MeetingDirectory;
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
                .ToListAsync();
        }

        public async Task<Meeting?> GetByIdAsync(int id)
            => await _context.Meetings
                .Include(m => m.Subject)
                .Include(m => m.User)
                .FirstOrDefaultAsync(m => m.Id == id);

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
                .Where(m => m.Users.Any(u => u.Id == userId))
                .Where(m =>
                    m.Date.ToDateTime(m.TimeTo) < now
                )
                .OrderByDescending(m => m.Date)
                .ThenByDescending(m => m.TimeFrom)
                .ToListAsync();
        }
        public async Task<List<Meeting>> GetActiveMeetingsForUserAsync(int userId)
        {
            var now = DateTime.Now;

            return await _context.Meetings
                .Include(m => m.Subject)
                .Include(m => m.User)
                .Where(m => m.Users.Any(u => u.Id == userId))
                .Where(m =>
                    m.Date.ToDateTime(m.TimeFrom) > now
                )
                .OrderBy(m => m.Date)
                .ThenBy(m => m.TimeFrom)
                .ToListAsync();
        }

        public async Task<Meeting?> GetByIdForUpdateAsync(int id)
        {
            return await _context.Meetings.FindAsync(id);
        }

        public async Task<List<User>> GetParticipantsAsync(int meetingId)
        {
            var meeting = await _context.Meetings
            .Include(m => m.UsersNavigation)
            .FirstOrDefaultAsync(m => m.Id == meetingId);

            return meeting?.UsersNavigation.ToList() ?? new List<User>();
        }

        public async Task<bool> RemoveParticipantAsync(int meetingId, int userId)
        {
            var meeting = await _context.Meetings
                .Include(m => m.UsersNavigation)
                .FirstOrDefaultAsync(m => m.Id == meetingId);

            if (meeting == null)
                return false;

            var user = meeting.UsersNavigation
                .FirstOrDefault(u => u.Id == userId);

            if (user == null)
                return false;

            meeting.UsersNavigation.Remove(user);
            await _context.SaveChangesAsync();

            return true;
        }
    }
}
