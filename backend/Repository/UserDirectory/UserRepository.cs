using backend.Models;
using Microsoft.EntityFrameworkCore;
using backend.DTOs.UserDirectory;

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
                    .ThenInclude(f => f.City)
                .Include(u => u.University)
                .Include(u => u.Interests)
                .Include(u => u.StudyProgram)
                .ToListAsync();
        }

        public async Task<User?> GetByIdAsync(int id)
        {
            return await _context.Users
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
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

        public async Task<List<User>> GetRecommendedCandidatesAsync(int currentUserId)
        {
            var current = await _context.Users
                .Include(u => u.Interests)
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.StudyProgram)
                .FirstOrDefaultAsync(u => u.Id == currentUserId);

            if (current == null)
                return new List<User>();

            var currentInterestIds = current.Interests
                .Select(i => i.Id)
                .ToList();

            return await _context.Users
                .Where(u => u.Id != currentUserId && u.Activated)
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.StudyProgram)
                .Include(u => u.Interests)
                .Where(u =>
                    u.Faculty.CityId == current.Faculty.CityId ||
                    u.FacultyId == current.FacultyId ||
                    u.StudyProgramId == current.StudyProgramId ||
                    u.Interests.Any(i => currentInterestIds.Contains(i.Id))
                )
                .ToListAsync();
        }

        public async Task<List<User>> GetFilteredRecommendedUsersAsync(int currentUserId, RecommendedUserFilterDto filters)
        {
            var query = _context.Users
                .Include(u => u.Faculty).ThenInclude(f => f.City)
                .Include(u => u.University)
                .Include(u => u.StudyProgram)
                .Include(u => u.Interests)
                .Where(u => u.Id != currentUserId && u.Activated)
                .AsQueryable();

            bool hasFilters = filters.CityId.HasValue || filters.UniversityId.HasValue ||
                              filters.FacultyId.HasValue || filters.StudyProgramId.HasValue ||
                              !string.IsNullOrEmpty(filters.Gender) ||
                              !string.IsNullOrEmpty(filters.Status) ||
                              !string.IsNullOrEmpty(filters.StudyLevel) || 
                              (filters.ActivityTypeInterestIds != null && filters.ActivityTypeInterestIds.Any());

            if (!hasFilters)
            {
                var current = await _context.Users
                    .Include(u => u.Interests)
                    .Include(u => u.Faculty)
                    .FirstOrDefaultAsync(u => u.Id == currentUserId);

                if (current != null)
                {
                    var currentInterestIds = current.Interests.Select(i => i.Id).ToList();
                    query = query.Where(u =>
                        u.Faculty.CityId == current.Faculty.CityId ||
                        u.FacultyId == current.FacultyId ||
                        u.Interests.Any(i => currentInterestIds.Contains(i.Id))
                    );
                }
            }
            else
            {
                if (filters.CityId.HasValue)
                    query = query.Where(u => u.Faculty.CityId == filters.CityId);

                if (filters.UniversityId.HasValue)
                    query = query.Where(u => u.UniversityId == filters.UniversityId);

                if (filters.FacultyId.HasValue)
                    query = query.Where(u => u.FacultyId == filters.FacultyId);

                if (filters.StudyProgramId.HasValue)
                    query = query.Where(u => u.StudyProgramId == filters.StudyProgramId);

                if (!string.IsNullOrEmpty(filters.Gender) && filters.Gender != "Nije bitno")
                    query = query.Where(u => u.Gender == filters.Gender);

                if (!string.IsNullOrEmpty(filters.StudyLevel))
                    query = query.Where(u => u.StudyProgram.StudyLevel == filters.StudyLevel);

                if (filters.StudyYear.HasValue)
                    query = query.Where(u => u.StudyYear == filters.StudyYear);

                if (filters.ActivityTypeInterestIds != null && filters.ActivityTypeInterestIds.Any())
                {
                    query = query.Where(u =>
                        u.Interests.Any(i => filters.ActivityTypeInterestIds.Contains(i.Id))
                    );
                }

                if (!string.IsNullOrEmpty(filters.Status))
                {
                    var statusFilter = filters.Status.Trim().ToLower();
                    query = query.Where(u => u.Status.ToLower().Contains(statusFilter));
                }
            }

            return await query.ToListAsync();
        }

        public async Task<List<User>> GetBlockedUsersAsync(int userId)
        {
            var user = await _context.Users
                .Include(u => u.BlockedUsers)
                    .ThenInclude(bu => bu.Faculty)
                .Include(u => u.BlockedUsers)
                    .ThenInclude(bu => bu.University)
                .FirstOrDefaultAsync(u => u.Id == userId);

            return user?.BlockedUsers.ToList() ?? new List<User>();
        }

        public async Task<List<User>> GetBlockerUsersAsync(int userId)
        {
            var user = await _context.Users
                .Include(u => u.BlockerUsers)
                    .ThenInclude(bu => bu.Faculty)
                .Include(u => u.BlockerUsers)
                    .ThenInclude(bu => bu.University)
                .FirstOrDefaultAsync(u => u.Id == userId);

            return user?.BlockerUsers.ToList() ?? new List<User>();
        }

        public async Task<bool> UnblockUserAsync(int userId, int blockedUserId)
        {
            var user = await _context.Users
                .Include(u => u.BlockedUsers)
                .FirstOrDefaultAsync(u => u.Id == userId);

            if (user == null)
                return false;

            var blockedUser = user.BlockedUsers.FirstOrDefault(u => u.Id == blockedUserId);
            if (blockedUser == null)
                return false;

            user.BlockedUsers.Remove(blockedUser);
            await _context.SaveChangesAsync();

            return true;
        }

        public async Task<bool> BlockUserAsync(int userId, int blockedUserId)
        {
            var user = await _context.Users.Include(u => u.BlockedUsers)
                                           .FirstOrDefaultAsync(u => u.Id == userId);
            var blockedUser = await _context.Users.FindAsync(blockedUserId);

            if (user == null || blockedUser == null)
                return false;

            if (user.BlockedUsers.Any(u => u.Id == blockedUserId))
                return true;

            user.BlockedUsers.Add(blockedUser);

            await _context.SaveChangesAsync();

            return true;
        }
        public async Task<bool> UpdateUserLocationAsync(int userId, double latitude, double longitude)
        {
            var user = await _context.Users.FindAsync(userId);
            if (user == null)
                return false;

            user.Latitude = latitude;
            user.Longitude = longitude;

            await _context.SaveChangesAsync();
            return true;
        }

        public async Task<List<User>> GetUsersInRadiusAsync(
            int currentUserId,
            double latitude,
            double longitude,
            double radiusKm,
            RecommendedUserFilterDto? filters)
        {
            var current = await _context.Users
                .Include(u => u.Interests)
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.StudyProgram)
                .FirstOrDefaultAsync(u => u.Id == currentUserId);

            if (current == null)
                return new List<User>();

            var query = _context.Users
                .Include(u => u.Faculty)
                    .ThenInclude(f => f.City)
                .Include(u => u.University)
                .Include(u => u.StudyProgram)
                .Include(u => u.Interests)
                .Where(u => u.Id != currentUserId && u.Activated)
                .Where(u => u.Latitude != null && u.Longitude != null)
                .AsQueryable();

            if (filters != null)
            {
                var currentInterestIds = current.Interests.Select(i => i.Id).ToList();

                query = query.Where(u =>
                    u.Faculty.CityId == current.Faculty.CityId ||
                    u.FacultyId == current.FacultyId ||
                    u.StudyProgramId == current.StudyProgramId ||
                    u.Interests.Any(i => currentInterestIds.Contains(i.Id))
                );

                if (filters.CityId.HasValue)
                    query = query.Where(u => u.Faculty.CityId == filters.CityId);

                if (filters.UniversityId.HasValue)
                    query = query.Where(u => u.UniversityId == filters.UniversityId);

                if (filters.FacultyId.HasValue)
                    query = query.Where(u => u.FacultyId == filters.FacultyId);

                if (filters.StudyProgramId.HasValue)
                    query = query.Where(u => u.StudyProgramId == filters.StudyProgramId);

                if (!string.IsNullOrEmpty(filters.Gender))
                    query = query.Where(u => u.Gender == filters.Gender);

                if (!string.IsNullOrEmpty(filters.StudyLevel))
                    query = query.Where(u => u.StudyProgram.StudyLevel == filters.StudyLevel);

                if (filters.StudyYear.HasValue)
                    query = query.Where(u => u.StudyYear == filters.StudyYear);

                if (filters.ActivityTypeInterestIds != null && filters.ActivityTypeInterestIds.Any())
                {
                    query = query.Where(u =>
                        u.Interests.Any(i =>
                            filters.ActivityTypeInterestIds.Contains(i.Id) &&
                            i.InterestCategoryId == 2
                        )
                    );
                }

                if (filters.SubjectId.HasValue)
                {
                    query = query.Where(u =>
                        u.StudyProgram.Subjects.Any(s =>
                            s.Id == filters.SubjectId.Value &&
                            s.StudyYear == u.StudyYear
                        )
                    );
                }
            }

            return await query.ToListAsync();
        }
    }
}
