using backend.DTOs.MeetingDirectory;
using backend.Models;
using Microsoft.EntityFrameworkCore;
using MimeKit;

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
                .Include(m => m.UsersNavigation)
                .FirstOrDefaultAsync(m => m.Id == id);

        public async Task<Meeting?> GetByIdAsyncInv(int id)
            => await _context.Meetings
                .Include(m => m.Subject)
                .Include(m => m.Users)
                .Include(m => m.UsersNavigation)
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

        //public async Task<List<Meeting>> GetMeetingHistoryForUserAsync(int userId)
        //{
        //    var now = DateTime.Now;
        //    var today = DateOnly.FromDateTime(now);
        //    var currentTime = TimeOnly.FromDateTime(now);

        //    var allUserMeetings = await _context.Meetings
        //        .Include(m => m.Subject)
        //        .Include(m => m.User)
        //        .Include(m => m.UsersNavigation)
        //        .ToListAsync(); 

        //    var pastMeetings = allUserMeetings
        //        .Where(m => m.Date < today || (m.Date == today && m.TimeTo < currentTime))
        //        .OrderByDescending(m => m.Date)
        //        .ThenByDescending(m => m.TimeFrom)
        //        .ToList();

        //    return pastMeetings;
        //}

        public async Task<List<Meeting>> GetMeetingHistoryForUserAsync(int userId)
        {
            var now = DateTime.Now;
            var today = DateOnly.FromDateTime(now);
            var currentTime = TimeOnly.FromDateTime(now);

            var pastMeetings = await _context.Meetings
                .Include(m => m.Subject)
                .Include(m => m.User)
                .Include(m => m.UsersNavigation)
                .Where(m => m.UsersNavigation.Any(u => u.Id == userId))
                .Where(m => m.Date < today || (m.Date == today && m.TimeTo < currentTime))
                .OrderByDescending(m => m.Date)
                .ThenByDescending(m => m.TimeFrom)
                .ToListAsync();

            return pastMeetings;
        }

        public async Task<List<Meeting>> GetActiveMeetingsForUserAsync(int userId)
        {
            var nowDate = DateOnly.FromDateTime(DateTime.Now);
            var nowTime = TimeOnly.FromDateTime(DateTime.Now);

            return await _context.Meetings
                .Where(m =>
                    (m.Date > nowDate || (m.Date == nowDate && m.TimeTo >= nowTime)) &&
                    m.UsersNavigation.Any(u => u.Id == userId)
                )
                .ToListAsync();
        }

        public async Task<Meeting?> GetByIdForUpdateAsync(int id)
        {
            return await _context.Meetings.FindAsync(id);
        }

        //public async Task<List<User>> GetParticipantsAsync(int meetingId)
        //{
        //    var meeting = await _context.Meetings
        //        .Include(m => m.UsersNavigation)
        //        .ThenInclude(u => u.Faculty)      
        //        .Include(m => m.UsersNavigation)
        //        .ThenInclude(u => u.University)    
        //        .FirstOrDefaultAsync(m => m.Id == meetingId);

        //    return meeting?.UsersNavigation.ToList() ?? new List<User>();
        //}

        public async Task<List<User>> GetParticipantsAsync(int meetingId)
        {
            var meeting = await _context.Meetings
                .Include(m => m.UsersNavigation.Where(u => !u.IsBanned))
                    .ThenInclude(u => u.Faculty)
                .Include(m => m.UsersNavigation.Where(u => !u.IsBanned))
                    .ThenInclude(u => u.University)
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

            var currentDateTime = DateTime.Now;

            var meetingEndDateTime = meeting.Date.ToDateTime(meeting.TimeTo);

            if (DateTime.Now > meetingEndDateTime)
            {
                return false;
            }

            var user = meeting.UsersNavigation
                .FirstOrDefault(u => u.Id == userId);

            if (user == null)
                return false;

            meeting.UsersNavigation.Remove(user);
            await _context.SaveChangesAsync();

            return true;
        }

        public async Task<List<User>> GetRequestsAsync(int meetingId)
        {
            var meeting = await _context.Meetings
                .Include(m => m.Users)
                .ThenInclude(u => u.Faculty)
                .Include(m => m.Users)
                .ThenInclude(u => u.University)
                .FirstOrDefaultAsync(m => m.Id == meetingId);

            return meeting?.Users.ToList() ?? new List<User>();
        }

        public async Task<bool> RemoveRequestAsync(int meetingId, int userId)
        {
            var meeting = await _context.Meetings
                .Include(m => m.Users)
                .FirstOrDefaultAsync(m => m.Id == meetingId);

            if (meeting == null)
                return false;

            var user = meeting.Users
                .FirstOrDefault(u => u.Id == userId);

            if (user == null)
                return false;

            meeting.Users.Remove(user);
            await _context.SaveChangesAsync();

            return true;
        }
        public IQueryable<Meeting> GetOpenMeetingsExcludingUserQuery(int userId)
        {
            var nowDate = DateOnly.FromDateTime(DateTime.Now);
            var nowTime = TimeOnly.FromDateTime(DateTime.Now);

            return _context.Meetings
                .Include(m => m.Subject)
                .Include(m => m.User)
                    .ThenInclude(u => u.Interests)
                .Include(m => m.UsersNavigation)
                    .ThenInclude(u => u.UserRatingRatedUsers)
                .Where(m =>
                    (m.Date > nowDate || (m.Date == nowDate && m.TimeTo >= nowTime)) &&
                    !m.UsersNavigation.Any(u => u.Id == userId) &&
                    m.UserId != userId &&
                    m.Type == "Javni sastanak"
                );
        }
        public async Task<List<Meeting>> GetOpenMeetingsExcludingUserAsync(int userId)
        {
            return await GetOpenMeetingsExcludingUserQuery(userId).ToListAsync();
        }
        public async Task<bool> InviteUsersToMeetingAsync(int meetingId, List<int> userIds)
        {
            var meeting = await _context.Meetings
                .Include(m => m.Users)
                .FirstOrDefaultAsync(m => m.Id == meetingId);

            if (meeting == null) return false;

            foreach (var userId in userIds)
            {
               
                if (meeting.Users.Any(u => u.Id == userId)) continue;

                var user = await _context.Users.FindAsync(userId);
                if (user != null)
                {
                    meeting.Users.Add(user);
                }
            }

            await _context.SaveChangesAsync();
            return true;
        }

        public async Task<List<User>> GetOtherParticipantsAsync(int meetingId, int userId)
        {
            var meeting = await _context.Meetings
                .Include(m => m.UsersNavigation)
                .FirstOrDefaultAsync(m => m.Id == meetingId); 

            if (meeting == null) return new List<User>();

            
            return meeting.UsersNavigation
                .Where(u => u.Id != userId)
                .ToList();
        }


        public async Task<bool> IsUserMeetingMemberAsync(int userId, int meetingId)
        {
            return await _context.Meetings
            .AnyAsync(m => m.Id == meetingId &&
                           m.UsersNavigation.Any(u => u.Id == userId));
        }

        public async Task<List<Meeting>> GetMeetingsForUserAsync(int userId)
        {
            return await _context.Meetings
                .Where(m => m.UsersNavigation.Any(u => u.Id == userId))
                .Include(m => m.User) 
                .Include(m => m.UsersNavigation)
                .ToListAsync();

            
        }
        public async Task<List<int>> GetMeetingIdsForUserAsync(int userId)
        {
            return await _context.Meetings
                .Where(m => m.UsersNavigation.Any(u => u.Id == userId))
                .Select(m => m.Id)
                .ToListAsync();
        }
        public async Task<Meeting?> GetMeetingWithParticipantsAsync(int meetingId)
        {
            return await _context.Meetings
                .Where(m => m.Id == meetingId)
                .Include(m => m.User)
                .Include(m => m.UsersNavigation)
                .FirstOrDefaultAsync();
        }

        public async Task AddUserToPublicMeetingNavigationAsync(int meetingId, int userId)
        {
            var meeting = await _context.Meetings
               .Include(m => m.UsersNavigation)
               .FirstOrDefaultAsync(m => m.Id == meetingId);

            if (meeting == null)
            {
                throw new Exception("Sastanak nije pronađen.");
            }

            if (meeting.Type != "Javni sastanak")
            {
                throw new InvalidOperationException("Možete se direktno pridružiti samo javnim sastancima.");
            }

            if (meeting.UsersNavigation.Any(u => u.Id == userId))
            {
                return; 
            }
            var userToAdd = new User { Id = userId };

            _context.Users.Attach(userToAdd);

            meeting.UsersNavigation.Add(userToAdd);

            await _context.SaveChangesAsync();
        }
        public async Task AddUserToPrivateMeetingNavigationAsync(int meetingId, int userId)
        {
            Console.WriteLine($"[DEBUG] AddUserToPrivateMeetingNavigationAsync called. meetingId={meetingId}, userId={userId}");

            var meeting = await _context.Meetings
               .Include(m => m.UsersNavigation)
               .Include(m => m.Users)
               .FirstOrDefaultAsync(m => m.Id == meetingId);

            Console.WriteLine($"[DEBUG] Meeting found: {meeting != null}");
            if (meeting != null)
                Console.WriteLine($"[DEBUG] Meeting.Type = '{meeting.Type}'");

            if (meeting == null)
            {
                throw new Exception("Sastanak nije pronađen.");
            }

            if (meeting.Type != "Privatni sastanak")
            {
                throw new InvalidOperationException("Možete poslati zahtev samo ukoliko je sastanak privatan");
            }

            var userFromInvitedList = meeting.Users.FirstOrDefault(u => u.Id == userId);

            if (meeting.UsersNavigation.Any(u => u.Id == userId))
            {
                return;
            }

            meeting.UsersNavigation.Add(userFromInvitedList);

            //var userToAdd = new User { Id = userId };

            //_context.Users.Attach(userToAdd);

            //meeting.UsersNavigation.Add(userToAdd);
            Console.WriteLine($"[DEBUG] User {userId} dodan u privatni sastanak {meetingId}");

            await _context.SaveChangesAsync();
            Console.WriteLine($"[DEBUG] SaveChangesAsync uspešno izvršen.");
        }
    }
}
